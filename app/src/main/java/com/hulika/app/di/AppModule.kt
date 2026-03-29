package com.hulika.app.di

import android.content.Context
import com.hulika.app.data.local.SettingsDataStore
import com.hulika.app.audio.HapticsManager
import com.hulika.app.audio.SoundEffectManager
import com.hulika.app.data.remote.CloudFunctionsClient
import com.hulika.app.data.remote.FirebaseAuthManager
import com.hulika.app.data.remote.FirebaseRoomManager
import com.hulika.app.data.repository.WordRepository
import com.hulika.app.voicechat.WebRtcManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideWordRepository(@ApplicationContext context: Context): WordRepository {
        return WordRepository(context)
    }

    @Provides
    @Singleton
    fun provideSettingsDataStore(@ApplicationContext context: Context): SettingsDataStore {
        return SettingsDataStore(context)
    }

    @Provides
    @Singleton
    fun provideFirebaseAuthManager(): FirebaseAuthManager {
        return FirebaseAuthManager()
    }

    @Provides
    @Singleton
    fun provideFirebaseRoomManager(): FirebaseRoomManager {
        return FirebaseRoomManager()
    }

    @Provides
    @Singleton
    fun provideCloudFunctionsClient(): CloudFunctionsClient {
        return CloudFunctionsClient()
    }

    @Provides
    @Singleton
    fun provideWebRtcManager(@ApplicationContext context: Context): WebRtcManager {
        return WebRtcManager(context)
    }

    @Provides
    @Singleton
    fun provideSoundEffectManager(
        @ApplicationContext context: Context,
        settingsDataStore: SettingsDataStore
    ): SoundEffectManager {
        return SoundEffectManager(context, settingsDataStore)
    }

    @Provides
    @Singleton
    fun provideHapticsManager(
        @ApplicationContext context: Context,
        settingsDataStore: SettingsDataStore
    ): HapticsManager {
        return HapticsManager(context, settingsDataStore)
    }
}
