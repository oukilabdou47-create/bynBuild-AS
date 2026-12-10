# Shadow Mapper Pro — Android / Kotlin

A functional Android starter release for user-configured physical keyboard-to-screen tap mapping.

## Implemented
- Jetpack Compose dark dashboard.
- Create, select, edit and delete local game profiles.
- Profile persistence using Android SharedPreferences.
- Key-to-normalized-screen-coordinate mapping editor.
- Supported keys: W/A/S/D, Space, Enter, J/K/L, U/I, Q/E/R/F, Shift.
- Profile JSON import/export through Android document picker.
- Basic mouse and keyboard event monitor while the app is foregrounded.
- Optional AccessibilityService that maps configured key-down events to a single tap only when the configured target package is foreground.
- Explicit Android Accessibility settings handoff.

## Important limitations
This is a functional first release, not a guaranteed clone of any commercial product. Android and individual games may restrict accessibility gesture injection, overlays, HID input, or background behavior. Compatibility must be tested on each device/game. It does not bypass anti-cheat, DRM, app sandboxing, or game protections. It intentionally does not include macros, recoil automation, rapid-fire automation, or hidden background control.

## Build requirements
- Android Studio Ladybug or newer
- JDK 17
- Android SDK 35
- Internet access for the first Gradle dependency sync

Open the folder in Android Studio and run the `app` configuration on a physical Android device.

## Enable mapping
1. Create a profile.
2. Enter the exact package name of the target app (for example, obtain it from the app's Android details / developer documentation).
3. Save and activate the profile.
4. Open the Mapping Editor and add key mappings with screen positions.
5. Open Android Accessibility settings and explicitly enable Shadow Mapper Pro.
6. Test in a compatible app. Disable the service any time from Android Settings.

## JSON profile format
The app exports a versioned `shadow-mapper-profile-v1` JSON document. Keep backups before importing profiles from untrusted sources.

## GitHub private repository
Create a new repository named `ShadowMapperPro` and choose **Private**. Then:
```bash
git init
git add .
git commit -m "Shadow Mapper Pro 1.0.0"
git branch -M main
git remote add origin YOUR_PRIVATE_REPOSITORY_URL
git push -u origin main
```
Never commit signing keys, passwords, personal data, or GitHub tokens.
