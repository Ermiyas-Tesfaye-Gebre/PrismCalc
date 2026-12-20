# Keep Room database, entities, and DAOs
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao interface *
-keep class com.prismcalc.app.data.local.** { *; }
-dontwarn androidx.room.paging.**

# Keep domain enums persisted by name via Room and DataStore (valueOf / .name)
-keep enum com.prismcalc.app.domain.model.** { *; }
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Preserve annotations, generics & clean line numbers (Hilt, Room, Coroutines)
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
