# Realistic Weather (Phase 1 – Projektgrundlage)

Eigenständige Wetter-Engine für Minecraft 1.21.1 / NeoForge.

## Entwicklungsumgebung

- **JDK 21** (z.B. Temurin/Adoptium 21). Exakt Java 21, nicht neuer/älter.
- **IDE**: IntelliJ IDEA (empfohlen, Gradle-Import läuft dort am zuverlässigsten)
  oder Eclipse.
- **Gradle**: wird über den Wrapper verwaltet, Ziel-Version **8.10.2**.

## Gradle Wrapper vervollständigen (einmalig notwendig)

Dieses Projekt enthält `gradlew`, `gradlew.bat` und
`gradle/wrapper/gradle-wrapper.properties` als Text-/Skriptdateien nach dem
Standard-Gradle-Wrapper-Format. Die vierte, binäre Datei
`gradle/wrapper/gradle-wrapper.jar` fehlt absichtlich. Ohne sie funktionieren
`./gradlew` / `gradlew.bat` nicht.

Mit lokal installiertem Gradle 8.10.2 im Projektordner ausführen:
```
gradle wrapper --gradle-version 8.10.2
```
Das erzeugt die fehlende Wrapper-JAR und aktualisiert die Skripte.

## Projekt öffnen

1. Repository klonen oder Projektordner öffnen.
2. In IntelliJ IDEA: "Open" → Projektordner wählen → Gradle-Import bestätigen.
3. Der erste Import benötigt Internetzugang, um NeoForge und Minecraft-Abhängigkeiten zu laden.
4. Die Gradle-Run-Konfigurationen `runClient` und `runServer` stehen anschließend bereit.

## Testen

- `runClient` startet Minecraft mit der Mod.
- `runServer` startet einen dedizierten Testserver.
- `gradle test` führt die JUnit-5-Tests aus, sofern Gradle lokal installiert ist.
- Nach Vervollständigung des Wrappers funktionieren auch `gradlew.bat test` und `./gradlew test`.

## Lokaler Build über build.bat

Unter Windows `build.bat` doppelklicken. Das Skript prüft Java, verwendet den vollständigen
Gradle Wrapper oder fällt auf ein systemweit installiertes Gradle zurück, führt
`clean build` aus und hält das Fenster anschließend offen.

## GitHub Actions

Der Workflow unter `.github/workflows/build.yml` startet bei jedem Push, Pull Request
und manuell über *Actions → Build → Run workflow*. Er richtet Java 21 und Gradle 8.10.2
ein, führt `gradle clean build` inklusive Tests aus und lädt bei Erfolg das Artifact
`realisticweather-jar` hoch. Testberichte werden auch bei fehlgeschlagenem Build
als `test-results` bereitgestellt.

## Versionshinweis

In `gradle.properties` ist NeoForge `21.1.194` als Startwert für Minecraft 1.21.1
eingetragen. Vor dem ersten Build die passende 21.1.x-Version und Parchment-Version
anhand der offiziellen Projektseiten prüfen.

## Status

Phase 1 enthält Mod-Registrierung, Logging, Testinfrastruktur und die Zielpaketstruktur.
Wetterfunktionen werden ab Phase 2 implementiert.
