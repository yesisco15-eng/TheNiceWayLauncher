# The Nice Way Launcher

**The Nice Way Launcher** is an independent Android launcher project for Minecraft Java Edition.

## Active Android app

The native application is in the native-launcher/ directory. It is written in Kotlin with Jetpack Compose and is built independently. The APK build workflow compiles only this project; it does not import or compile Millida Launcher.

### Current milestone

- Native Android app and custom green interface.
- Responsive tablet/phone navigation.
- Home screen, build screen and version selector.
- Version choices include 1.12.2, 1.16.5, 1.20.1 and newer versions.

### Not implemented yet

Minecraft installation and launching, Java runtime management, Microsoft account authentication, mod/loader installation, skin editor, multiplayer and server management are future milestones. The version selector is currently UI only; selecting a version does not install or launch the game.

## Build

GitHub Actions builds the debug APK from native-launcher/:

https://github.com/yesisco15-eng/TheNiceWayLauncher/actions

No Android SDK installation is required on the user's device.

## Important

This is an independent community project. It is not an official Minecraft product and is not approved by or associated with Mojang or Microsoft. Minecraft is a trademark of Mojang Synergies AB / Microsoft.
