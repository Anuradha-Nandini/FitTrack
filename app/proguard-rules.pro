# Keep Room entities/DAOs and LiteRT native bindings safe during shrinking
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep class org.tensorflow.lite.** { *; }
-dontwarn org.tensorflow.lite.**
