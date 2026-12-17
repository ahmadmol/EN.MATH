# EN.MATH L3 (KMP). Compose, coroutines and Compose resources ship their own consumer rules;
# the app itself uses no reflection, so nothing else needs keeping.
-dontwarn org.jetbrains.skiko.**

# The character clip counters serve the debug build's lab only (androidApp/src/debug): stripped from release.
-assumenosideeffects class com.ahmadmol.enmath.l3.ui.ClipDiagnostics { *; }
