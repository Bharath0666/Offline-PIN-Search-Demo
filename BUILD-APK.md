# Build the Offline PIN Demo APK

This is a Java-only Android project. The demo checks a sample PIN entirely inside its own screen. It has no Accessibility Service, does not interact with other apps, and does not access files or networks.

## Build with GitHub Actions

1. Create a GitHub repository.
2. Upload the **contents** of this folder so the repository root contains `.github`, `app`, `build.gradle`, and `settings.gradle`.
3. Push to the `main` branch, or open **Actions → Build debug APK → Run workflow**.
4. Open the completed workflow run and download the `offline-pin-demo-debug-apk` artifact.
5. Extract the artifact and install `app-debug.apk` on your Android device.

## Build locally

Open this folder in Android Studio and select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

The project uses Android Gradle Plugin 8.5.2, compile SDK 34, and minimum Android 7.0 (API 24).
