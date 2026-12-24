<div align="center">

<img src="docs/images/tannine-icon.svg" alt="Tannine app icon" width="120">

# Tannine

### Keep your screen awake where it matters.

An Android app that keeps the screen on exactly where you need it.

<p>
  <a href="#features">Features</a>
  &nbsp;&bull;&nbsp;
  <a href="#getting-started">Getting started</a>
  &nbsp;&bull;&nbsp;
  <a href="#roadmap">Roadmap</a>
</p>

![Android](https://img.shields.io/badge/Android-7.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.x-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Status](https://img.shields.io/badge/Status-Early%20development-F5A623?style=for-the-badge)

</div>

<br>

## The idea

Apps such as recipes, navigation, reading, and monitoring tools are much more useful when the display does not turn off halfway through a task. Android's system-wide screen-timeout setting solves that problem, but it also affects every app on the phone.

Tannine takes a more selective approach. Register the apps that need an always-on screen, and Tannine keeps the display awake only while one of those apps is in the foreground.

The idea was inspired by [Kaffeine](https://play.google.com/store/apps/details?id=com.neilsayok.caffeine&hl=en&pli=1). Kaffeine provides a simple device-wide toggle; Tannine is being built for app-specific control.

## See it in action

Tannine's main screen lets you switch between **Selected apps** and **Universal** mode, then turn the service on or off independently. 

<div align="center">

| Selection Mode | Universal Mode | Customize appearance |
|:---:|:---:|:---:|
| <img src="docs/images/selection_mode.png" alt="Tannine app selection screen" width="220"> | <img src="docs/images/universal_mode.png" alt="Tannine enabled with a selected app" width="220"> | <img src="docs/images/settings.png" alt="Tannine appearance settings" width="220"> |

</div>

## Features

<table>
<tr>
<td width="50%" valign="top">

### App-specific control

Choose exactly which apps are allowed to keep the screen awake. Other apps continue to use the normal device screen timeout.

</td>
<td width="50%" valign="top">

### Two operating modes

Use **Selected apps** for app-specific behavior or **Universal** to keep the screen awake across the entire device.

</td>
</tr>
<tr>
<td width="50%" valign="top">

### Independent service toggle

Switch the Tannine service on or off independently from the selected mode. Changing modes does not delete your selected apps.

</td>
<td width="50%" valign="top">

### Quick Settings tile

Toggle the service from the Android Quick Settings panel. The tile follows the mode selected in the app.

</td>
</tr>
</table>

## How it works

1. On first launch, pick how Tannine sees the open app: **Usage access (timer)** checks every 3 seconds while the screen is on, or **Accessibility (instant)** reacts to app switches at once without a timer. You can change this later in the app.
2. Choose **Selected apps** or **Universal** mode. Universal mode works without a detection method.
3. In Selected apps mode, register the apps you want Tannine to manage.
4. Grant permission to modify system settings, and the permission for your detection method.
5. Turn the service on from the app or the Quick Settings tile.
6. In Selected apps mode, open a registered app—the screen stays awake while it is in the foreground. When a chosen app closes, Tannine waits 2 seconds before it restores the normal timeout, so fast app switches do not flicker.
7. In Universal mode, the screen stays awake across the device while the service is on.
8. The screen timeout is restored while the screen is off. Turn the service off to restore your normal screen timeout.

Tannine does not read the content of other apps. It only uses foreground-app information to decide when the screen-awake behavior should be active.

### Quick Settings

The Quick Settings tile is a service toggle, not a mode selector yet. It respects whichever mode is currently selected in Tannine and updates the app's service state when you return to the main screen. Choosing the mode directly from Quick Settings is planned for a future iteration.

## Getting started

### Requirements

- Android 7.0 (API 24) or newer
- Android Studio
- JDK 17

### Build and run

```powershell
git clone https://github.com/Shitdroid/Tannine.git
cd Tannine
.\gradlew.bat assembleDebug
```

The debug APK will be available at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

You can also open the project in Android Studio and run the `app` configuration on a connected device or emulator.

### Updates and releases

To install a new build over an older install, the new APK must use the same app ID, the same signing key, and a higher `versionCode` than the installed app.

- Keep `applicationId` as `com.shidroid.tannine`.
- Increase `versionCode` in `app/build.gradle.kts` for every release. Also update `versionName` when the user-visible version changes.
- Sign every release with the same keystore. Set these Gradle properties or environment variables before running the release build:
  - `TANNINE_KEYSTORE`: path to the keystore file
  - `TANNINE_KEYSTORE_PASSWORD`
  - `TANNINE_KEY_ALIAS`
  - `TANNINE_KEY_PASSWORD`

When `TANNINE_KEYSTORE` is not set, the release build uses the debug key. A debug key is tied to one machine, so do not publish builds signed with it.

Do not commit the keystore or its passwords to the repo.

### Permissions

Tannine asks for the following Android capabilities:

| Permission | Why it is needed |
|---|---|
| Usage access (timer method) | Identify which app is currently in the foreground |
| Accessibility (instant method, optional) | Get called when the window in front changes. Tannine does not read screen content |
| Modify system settings | Change and restore the screen timeout |
| Notifications | Show the foreground-service notification |
| Run at startup | Restore the watcher after a device reboot |

Permission names and setup screens may vary by Android version and device manufacturer.

## Roadmap

Tannine is intentionally starting small. These are the next planned improvements:

- [x] Add a device-wide keep-screen-awake toggle
- [ ] Start Tannine automatically when a registered app is opened
- [x] Add a Quick Settings tile
- [x] Improve onboarding and permission guidance
- [x] Add polished UI screenshots
- [ ] Add automated tests

Have an idea or a use case that would make Tannine more useful? Open an issue and describe it.

## Project structure

```text
app/src/main/java/com/shidroid/tannine/
├── MainActivity.kt             # Compose UI and app registration
├── WatcherService.kt           # Foreground monitoring service
├── ForegroundAppDetector.kt   # Current foreground-app detection
├── TimeoutController.kt        # Screen-timeout management
├── TannineTileService.kt       # Quick Settings tile
└── BootReceiver.kt             # Startup handling
```

## Contributing

Contributions are welcome. For changes involving foreground detection or screen-timeout behavior, test on a physical Android device when possible.

1. Create a focused branch.
2. Make your change and include UI screenshots when relevant.
3. Verify the app builds:

   ```powershell
   .\gradlew.bat assembleDebug
   ```

4. Open a pull request with a short explanation of the behavior change.

## License

Tannine is available under the [MIT License](LICENSE).

<div align="center">
<br>

Made for the apps that should stay open.

</div>
