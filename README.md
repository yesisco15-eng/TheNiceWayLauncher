# The Nice Way Launcher

Android launcher project. Initial source base: [Millida launcher-mobile](https://github.com/millida/launcher-mobile), licensed under GPL-3.0-only. This repository keeps its own branding and build workflow; upstream branding/assets and services are not ours.

## Build
Open **Actions → Build The Nice Way Launcher → Run workflow**. The workflow imports the upstream source into this repository on its first run, applies the app label/application ID, installs Android SDK components on GitHub's hosted runner, and builds a debug APK artifact.

No Android SDK download or installation is required on your tablet.

## Important compatibility target
Minecraft 1.12.2 + Forge + Java 8 is a required validation target, not yet a verified working feature. Do not treat a successful Android APK build as proof that this game profile launches. It must be tested on an Android ARM64 device with a clean 1.12.2 Forge profile and representative mods.

## License and attribution
The imported launcher source is distributed under GPL-3.0-only. See the upstream license and preserve all required notices. Millida trademarks, logos, artwork, and hosted services are not included as our branding or services. Minecraft is not affiliated with Mojang or Microsoft.
