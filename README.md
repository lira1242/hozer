# Dexter Client

Fabric client mod for Minecraft 1.21.11 (Java 21, Yarn mappings).

- Glass ClickGUI (Right Shift), glass HUD, main menu with buttons on the left and the client name on the right.
- Modules: KillAura (hostile mobs only), AutoTotem, ESP, Item ESP, Fullbright, Fly (singleplayer test), Sprint, AutoRespawn.
- Config: `config/dexter.json`.

## Build
GitHub: push to `main`, open the Actions tab, download the `dexter-client` artifact.
Local: Gradle 9.2.1 + JDK 21, then `gradle build`. Jar: `build/libs/dexter-client-0.1.0.jar`.
Install: put the jar and Fabric API (0.139.5+1.21.11) into the `mods` folder.

## Status
Stage 1. Not yet verified in game. See the CI log for compiler errors.
