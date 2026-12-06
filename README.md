# todo-android

Lean TODO app for Android.

The goal is an app that is as small and fast as possible. It uses only the
Android framework: no AndroidX, AppCompat, Material Components, Compose,
Kotlin standard library or third-party libraries. Release builds are shrunk
with R8 and unused resources are removed.

| | |
|---|---|
| Language | Java 17 |
| Minimum Android version | 8.0 (API level 26) |
| Target Android version | 16 (API level 36) |
| Theme | Built-in `@android:style/Theme.Material.Light` |
| Release APK size | about 8 kilobytes (8,272 bytes) |

## Build

Needs JDK (Java Development Kit) 17 or newer and the Android SDK (Software
Development Kit), for example from Android Studio.

```sh
./gradlew assembleRelease
# -> app/build/outputs/apk/release/app-release.apk
```

The release build is signed with the debug key so it installs for testing.
Set up a real signing configuration in `app/build.gradle.kts` before
publishing.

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
