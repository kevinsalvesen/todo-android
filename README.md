# ktodo

Lean to-do app for Android.

**Install:** open
[ktodo.apk](https://github.com/kevinsalvesen/todo-android/releases/latest/download/ktodo.apk)
on your phone and allow your browser to install apps when Android asks.
Every push to `main` publishes a new
[release](https://github.com/kevinsalvesen/todo-android/releases), signed
with the same key, so a new version installs over the old one and keeps
your lists.

The goal is an app that is as small and fast as possible. It uses only the
Android framework: no AndroidX, AppCompat, Material Components, Compose,
Kotlin standard library or third-party libraries. Release builds are shrunk
with R8 and unused resources are removed.

## What it does

- The start screen shows your lists with the number of open items. Tap
  **New list** to add one; long-press a list to rename or delete it.
- Tap a list to open it. Type in **Add an item** and press the keyboard's
  done key to add an item (the keyboard stays open for the next one).
- Tick an item to move it to the collapsible **Completed** section; untick
  it there to move it back. Long-press an item to delete it.
- Light or dark: the app follows the device's dark mode setting (Android 10
  and newer) and switches as soon as it changes.
- Everything is saved after each change to one small private file, written
  atomically with the framework's `AtomicFile`.

| | |
|---|---|
| Language | Java 17 |
| Minimum Android version | 8.0 (API level 26) |
| Target Android version | 16 (API level 36) |
| Theme | Built-in `Theme.Material.Light`, or `Theme.Material` in dark mode |
| Release APK size | about 15 kilobytes (15,608 bytes) |

## Build

Needs JDK (Java Development Kit) 17 or newer and the Android SDK (Software
Development Kit), for example from Android Studio.

```sh
./gradlew assembleRelease
# -> app/build/outputs/apk/release/app-release.apk
```

Local builds are signed with the debug key. Published builds are signed in
GitHub Actions with the release key, read from two repository secrets:
`KTODO_KEYSTORE_BASE64` (the PKCS 12 keystore, base64-encoded; key alias
`ktodo`) and `KTODO_KEYSTORE_PASSWORD` (used for both keystore and key). Keep
a copy of the keystore: without it, later builds cannot update an installed
app.

## Keeping it small

- Build views in code or with framework widgets; avoid XML layouts where
  code is just as clear.
- Use vector drawables, not bitmaps.
- Keep `enableKotlin = false` in `app/build.gradle.kts` while the app is
  Java-only: the Android Gradle Plugin's built-in Kotlin support otherwise
  adds the Kotlin standard library, which made the APK 21.6 kilobytes.
- Think twice before adding any entry under `dependencies { }`: a single
  AndroidX library can add hundreds of kilobytes.
- The GitHub Actions workflow reports the release APK size and lists its
  contents in the job summary on every push.
