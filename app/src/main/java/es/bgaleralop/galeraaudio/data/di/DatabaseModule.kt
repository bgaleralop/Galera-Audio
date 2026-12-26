package es.bgaleralop.galeraaudio.data.di

import android.content.Context
import androidx.room3.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import es.bgaleralop.galeraaudio.data.local.db.GaleraDatabase
import es.bgaleralop.galeraaudio.data.local.db.PlaylistDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideGaleraDatabase(
        @ApplicationContext context: Context
    ): GaleraDatabase = Room.databaseBuilder(
        context,
        GaleraDatabase::class.java,
        "galera.db"
    ).build()

    @Provides
    fun providePlaylistDao(database: GaleraDatabase): PlaylistDao =
        database.playlistDao()
}