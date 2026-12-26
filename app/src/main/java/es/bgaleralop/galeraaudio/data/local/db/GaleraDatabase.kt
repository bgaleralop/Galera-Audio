package es.bgaleralop.galeraaudio.data.local.db

import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(
    entities = [
        PlaylistEntity::class,
        PlaylistTrackCrossRef::class
    ],
    version = 1,
    exportSchema = true
)
abstract class GaleraDatabase : RoomDatabase() {
    abstract fun playlistDao(): PlaylistDao
}