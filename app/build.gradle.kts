// Bloat-free Android app: plain framework only. No AndroidX, AppCompat,
// Material Components, Compose, Kotlin standard library or other libraries.
// Do not add a `dependencies { }` block without weighing its size cost.
plugins {
    id("com.android.application")
}

android {
    namespace = "io.github.kevinsalvesen.ktodo"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.kevinsalvesen.ktodo"
        // Android 8.0: lets the launcher icon be a vector adaptive icon with
        // no bitmap fallbacks.
        minSdk = 26
        targetSdk = 36
        // Continuous integration passes the build number, so each published
        // APK has a higher version code and installs as an update.
        val build = (findProperty("buildNumber") as String?)?.toInt() ?: 1
        versionCode = build
        versionName = "0.1.$build"
    }

    // Release key for published builds. Continuous integration writes the
    // keystore from GitHub secrets and points these variables at it; local
    // builds without them fall back to the debug key.
    val releaseKeystore = System.getenv("KTODO_KEYSTORE_PATH")
    signingConfigs {
        if (releaseKeystore != null) {
            create("release") {
                storeFile = file(releaseKeystore)
                storePassword = System.getenv("KTODO_KEYSTORE_PASSWORD")
                keyAlias = "ktodo"
                keyPassword = System.getenv("KTODO_KEYSTORE_PASSWORD")
            }
        }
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
            signingConfig = signingConfigs.findByName("release")
                ?: signingConfigs.getByName("debug")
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
