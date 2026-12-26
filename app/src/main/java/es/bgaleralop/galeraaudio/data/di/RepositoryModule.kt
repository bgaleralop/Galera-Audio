package es.bgaleralop.galeraaudio.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import es.bgaleralop.galeraaudio.data.repository.AudioRepositoryImpl
import es.bgaleralop.galeraaudio.data.repository.PlaylistRepositoryRoomImpl
import es.bgaleralop.galeraaudio.data.repository.PreferencesRepositoryImpl
import es.bgaleralop.galeraaudio.domain.repository.AudioRepository
import es.bgaleralop.galeraaudio.domain.repository.PlaylistRepository
import es.bgaleralop.galeraaudio.domain.repository.PreferencesRepository
import javax.inject.Singleton

private val Context.galeraDataStore by preferencesDataStore(name = "galera_audio_prefs")


@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

     @Binds
     @Singleton
     abstract fun bindAudioRepository(
         impl: AudioRepositoryImpl
     ): AudioRepository

     @Binds
     @Singleton
     abstract fun bindPreferencesRepository(
         impl: PreferencesRepositoryImpl
     ): PreferencesRepository

    @Binds
    @Singleton
    abstract fun bindPlaylistRepository(
        impl: PlaylistRepositoryRoomImpl
    ): PlaylistRepository
}

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {
    @Provides
    @Singleton
    fun providePreferencesDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> = context.galeraDataStore
}