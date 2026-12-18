# Screen Off Tile

Screen Off Tile is a small Android app that adds a Quick Settings tile for locking the device screen. It uses Android's Device Administrator API to perform the lock.

## Requirements

- Android 7.0 (API 24) or later
- Android Studio, or a local Android SDK and Gradle installation
- JDK 17 to build the app

## Install and set up

1. Install and open **Screen Off**.
2. Tap **Activate Device Admin** and approve the system prompt. This permission is required for the tile to lock the screen.
3. Add the tile to Quick Settings:
   - On Android 13 or later, tap **Add Tile to Quick Settings** in the app and confirm the system prompt.
   - On earlier Android versions, open the Quick Settings editor and drag **Screen Off** into the active tiles.
4. Tap the tile to lock the screen.

To uninstall the app, open it and tap **Deactivate Device Admin** first.

## Build locally

Install JDK 17, Gradle, and Android SDK Platform 35, then run from the project root:

```sh
gradle assembleDebug
```

The debug APK is written to:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Download from GitHub Actions

The **Build Screen Off APK** workflow runs on pushes to `main` or `master`, and can also be started manually from the repository's **Actions** tab. Download the **ScreenOff-APK** artifact from a successful run. Pushing a version tag such as `v1.0` also creates a GitHub Release and attaches the debug APK.

The workflow produces a debug-signed APK for testing and direct installation; it is not a Play Store release build. Debug signing keys may differ between builds, so a later APK might not install as an update over an earlier one.

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE) for details.
