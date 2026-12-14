-keepattributes *Annotation*
-keepclassmembers class * {
    @androidx.annotation.Keep <methods>;
}
-keep class com.raastaable.core.database.** { *; }
-dontwarn org.osmdroid.**
-dontwarn com.google.ai.edge.litert.**
