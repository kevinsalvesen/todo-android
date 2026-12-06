# The Android Gradle plugin keeps the activity named in the manifest.
# Strip debug logging calls from release builds.
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
