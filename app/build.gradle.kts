// Bloat-free Android app: plain framework only. No AndroidX, AppCompat,
// Material Components, Compose, Kotlin standard library or other libraries.
// Do not add a `dependencies { }` block without weighing its size cost.
plugins {
    id("com.android.application")
}

android {
    namespace = "io.github.kevinsalvesen.todo"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.kevinsalvesen.todo"
        // Android 8.0: lets the launcher icon be a vector adaptive icon with
        // no bitmap fallbacks.
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
    }

    buildTypes {
        release {
            // R8: shrink, optimize and obfuscate code; drop unused resources.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            // Signed with the debug key so the release APK installs for
            // testing. Replace with a real signing config before publishing.
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    // Java-only module: turn off the Android Gradle Plugin's built-in Kotlin
    // support, which otherwise adds the Kotlin standard library and its
    // metadata files to the APK.
    enableKotlin = false

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // Leave out the encrypted dependency report Google Play would otherwise
    // read from the APK (there are no dependencies to report).
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    // One universal APK: there is no native code, so nothing to split by
    // ABI (application binary interface).
}
