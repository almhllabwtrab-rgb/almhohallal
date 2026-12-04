-keep class com.almizan.lawfirm.data.local.** { *; }
-keepclassmembers class * {
    @androidx.room.* <methods>;
}
