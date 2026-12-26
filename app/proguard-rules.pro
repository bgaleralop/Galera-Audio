# Room: conservar bases de datos, DAOs y entidades generadas
-keep class * extends androidx.room.RoomDatabase
-keep class * extends androidx.room3.RoomDatabase
-dontwarn androidx.room.**
-dontwarn androidx.room3.**

# Keep all Kotlin classes to prevent illegal access errors during obfuscation
-keep class kotlin.** { *; }
-keep class * implements androidx.lifecycle.LifecycleObserver

# Keep all Coroutines classes
-keep class kotlinx.coroutines.** { *; }
-keep class * implements kotlinx.coroutines.CoroutineScope

-keep class es.bgaleralop.galeraaudio.playback.PlaybackService { *; }