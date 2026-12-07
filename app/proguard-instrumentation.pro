# JUnit discovers tests and rules reflectively in the instrumentation APK.
-keepattributes RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations,AnnotationDefault
-keepclasseswithmembers class com.ahmadmol.enmath.** {
    public <init>();
    @org.junit.Test <methods>;
}
-keepclassmembers class com.ahmadmol.enmath.** {
    @org.junit.Before <methods>;
    @org.junit.After <methods>;
    @org.junit.Rule <fields>;
    @org.junit.Rule <methods>;
}

# AndroidX Test publishes these as compile-time annotations on its Java APIs.
-dontwarn com.google.errorprone.annotations.CanIgnoreReturnValue
-dontwarn com.google.errorprone.annotations.MustBeClosed
