# AndroidJUnitRunner calls this shared dependency from the separate test APK.
-keep class androidx.tracing.Trace { *; }

# Baseline Profile collection: keep real class names so the rules match the release build.
# Shrinking and optimisation stay on, so startup measurements remain representative.
-dontobfuscate
