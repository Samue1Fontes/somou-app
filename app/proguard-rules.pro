# Room & Hilt rules are bundled via consumer ProGuard configs.
-keepattributes *Annotation*
-keepclassmembers class * {
    @androidx.room.ColumnInfo *;
}
