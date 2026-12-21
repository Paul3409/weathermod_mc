package de.realisticweather.clouds.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/**
 * Erste sichtbare Wolkenschicht. Die Wolken werden clientseitig als
 * prozedurale, langsam driftende Flächen gerendert und richten ihre
 * Bedeckung nach dem aktuellen Niederschlag aus.
 */
@EventBusSubscriber(modid = "realisticweather", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class DynamicCloudRenderer {
    private static final int GRID_RADIUS = 7;
    private static final double CELL_SIZE = 24.0;
    private static final double CLOUD_HEIGHT = 150.0;

    private DynamicCloudRenderer() {
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        Level level = minecraft.level;
        if (level == null) return;

        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        float rain = level.getRainLevel(partialTick);
        float thunder = level.getThunderLevel(partialTick);
        double coverage = 0.18 + rain * 0.42 + thunder * 0.18;

        var camera = event.getCamera().getPosition();
        double drift = level.getGameTime() * 0.012;
        double cloudY = CLOUD_HEIGHT - camera.y;
        long seed = level.getSeed();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        BufferBuilder buffer = Tesselator.getInstance().begin(
                VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        Matrix4f pose = event.getPoseStack().last().pose();

        int centerX = (int) Math.floor((camera.x + drift) / CELL_SIZE);
        int centerZ = (int) Math.floor(camera.z / CELL_SIZE);

        for (int x = -GRID_RADIUS; x <= GRID_RADIUS; x++) {
            for (int z = -GRID_RADIUS; z <= GRID_RADIUS; z++) {
                int cellX = centerX + x;
                int cellZ = centerZ + z;
                double noise = noise(seed, cellX, cellZ);
                if (noise > coverage) continue;

                double width = 10.0 + noise * 18.0;
                double depth = 9.0 + noise * 15.0;
                double worldX = cellX * CELL_SIZE - camera.x - drift;
                double worldZ = cellZ * CELL_SIZE - camera.z;
                float shade = (float) (0.72 + noise * 0.20);
                float alpha = (float) Math.min(0.82, 0.28 + (coverage - noise) * 0.9);

                quad(buffer, pose, (float) worldX, (float) cloudY, (float) worldZ,
                        (float) width, (float) depth, shade, alpha);
                quad(buffer, pose, (float) (worldX + width * 0.55), (float) (cloudY + 0.15),
                        (float) (worldZ + depth * 0.20), (float) (width * 0.48),
                        (float) (depth * 0.58), shade * 0.96f, alpha * 0.88f);
            }
        }

        BufferUploader.drawWithShader(buffer.buildOrThrow());
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static double noise(long seed, int x, int z) {
        long value = seed ^ (x * 0x9E3779B97F4A7C15L) ^ (z * 0xC2B2AE3D27D4EB4FL);
        value = (value ^ (value >>> 30)) * 0xBF58476D1CE4E5B9L;
        value = (value ^ (value >>> 27)) * 0x94D049BB133111EBL;
        value ^= value >>> 31;
        return (value >>> 11) * 0x1.0p-53;
    }

    private static void quad(BufferBuilder buffer, Matrix4f pose, float x, float y, float z,
                             float width, float depth, float shade, float alpha) {
        int red = Math.round(255 * shade);
        int green = Math.round(255 * shade);
        int blue = Math.round(255 * Math.min(1.0f, shade + 0.035f));
        int a = Math.round(255 * alpha);
        buffer.addVertex(pose, x, y, z).setColor(red, green, blue, a);
        buffer.addVertex(pose, x + width, y, z).setColor(red, green, blue, a);
        buffer.addVertex(pose, x + width, y, z + depth).setColor(red, green, blue, a);
        buffer.addVertex(pose, x, y, z + depth).setColor(red, green, blue, a);
    }
}
