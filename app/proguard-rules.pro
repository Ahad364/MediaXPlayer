# MediaX Player ProGuard / R8 Rules
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Keep Room entities & database classes
-keep class com.mediax.player.database.** { *; }
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Keep model classes
-keep class com.mediax.player.model.** { *; }
