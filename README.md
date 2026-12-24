# Clasher Network Menu (Minecraft 1.21.11, Fabric)

## Add your files
- Server address: SERVER_IP in src/main/java/net/clasher/menu/ClasherMenu.java
- Logo: src/main/resources/assets/clasher/textures/gui/logo.png (512x256, transparent)
- Owner skin (SatyamGamer911, already added): src/main/resources/assets/clasher/textures/gui/owner_skin.png

## Build
Install JDK 25, open a terminal in this folder, then:
- Windows: gradlew.bat build
- Mac/Linux: ./gradlew build

The mod is build/libs/clashermenu-0.1.0.jar (not the -sources one).
Put it in your mods folder along with Fabric API, using Fabric Loader for 1.21.11.

Or push this folder to a GitHub repository; the included workflow builds the jar.
