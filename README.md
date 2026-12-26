# Tecno? No problem (0.1, not yet compiled or device-tested)
No-root Android customization app. Java, framework APIs only.

## Build
- GitHub: upload the folder contents (including .github), open Actions > Build APK, download the debug-apk artifact.
- Android Studio: open the folder (JDK 17, Gradle 8.9). The Gradle wrapper is not included.
- Install: copy the APK to the phone and allow installation from that source.

## Features
Battery notification, lock wallpaper designer, accent/dark theme with import/export, volume sliders, screenshot rotate/share, notification edge glow, brightness slider, DND toggle, RAM readout, session timer, settings shortcuts.

## Not possible without privileges
Replacing the status bar, lock screen, notification shade or navigation bar; changing recents; RAM boosting; overclocking. Per-app volume has no public API.

## Not implemented yet
Widget editor, lock clock designs, icon styling, home organization tools, audio profiles, per-game profiles, custom floating panel, nav previews, AndroidX/Material 3/MVVM, animations beyond the glow.

## Compatibility
Android 8.0+. HiOS may restrict notification access or background services (especially for sideloaded apps).
