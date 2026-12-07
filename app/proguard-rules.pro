-keepattributes *Annotation*
-keepclassmembers class * {
    @androidx.room.Entity <fields>;
}
-dontwarn androidx.work.**
