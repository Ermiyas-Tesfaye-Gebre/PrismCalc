# Keep Room entities & Hilt generated classes
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
