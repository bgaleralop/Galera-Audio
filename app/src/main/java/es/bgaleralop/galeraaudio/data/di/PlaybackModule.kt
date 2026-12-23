package es.bgaleralop.galeraaudio.data.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import es.bgaleralop.galeraaudio.domain.usecase.ComputeSeekPositionUseCase
import es.bgaleralop.galeraaudio.domain.usecase.SavePlaybackSessionUseCase
import es.bgaleralop.galeraaudio.playback.PlaybackController
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PlaybackModule {
    @Provides
    @Singleton
    fun providePlaybackController(
        @ApplicationContext context: Context,
        computeSeekPosition: ComputeSeekPositionUseCase,
        savePlaybackSession: SavePlaybackSessionUseCase,
    ): PlaybackController = PlaybackController(
        context = context,
        computeSeekPosition = computeSeekPosition,
        savePlaybackSession = savePlaybackSession
    )
}