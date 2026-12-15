# The Nice Way Launcher

An independent Android launcher project built with Kotlin and Jetpack Compose. It does not import Millida source code.

## Current status
- Native green Minecraft-inspired interface for Android tablets and phones.
- Modrinth catalog and local downloaded-mod file list.
- Saved Minecraft Java server list with status checks.
- Play button can open an already-installed PojavLauncher or Amethyst app.

## Game runtime status
The Minecraft Java runtime is **not embedded** in this APK. The Play button hands off to a separately installed compatible launcher (PojavLauncher or Amethyst). The user still needs to install/configure the game and sign in through the official account flow in that engine. This is an interim bridge, not a built-in engine and not a direct one-tap game launch.

The standalone runtime integration, Microsoft authentication, full per-instance game directories, and validated Forge/Fabric launch remain future milestones. In particular, Forge 1.12.2 with Java 8 must be tested on a real ARM64 Android device before being marked supported.

Minecraft is not an official product of Mojang or Microsoft. Third-party engine components retain their own licenses and attribution.
