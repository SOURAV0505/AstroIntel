package com.astrointel.jyotish.di

import android.content.Context
import androidx.room.Room
import com.astrointel.jyotish.BuildConfig
import com.astrointel.jyotish.analytics.Analytics
import com.astrointel.jyotish.analytics.DebugAnalytics
import com.astrointel.jyotish.analytics.NoOpAnalytics
import com.astrointel.jyotish.data.local.db.AstroDatabase
import com.astrointel.jyotish.data.local.db.ChartDao
import com.astrointel.jyotish.data.local.db.DatabaseKeyStore
import com.astrointel.jyotish.data.local.prefs.SettingsRepositoryImpl
import com.astrointel.jyotish.data.repository.ChartRepositoryImpl
import com.astrointel.jyotish.domain.repository.ChartRepository
import com.astrointel.jyotish.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import net.sqlcipher.database.SQLiteDatabase
import net.sqlcipher.database.SupportFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AstroDatabase {
        // Encrypted Room (SQLCipher). Passphrase is device-bound via Keystore.
        SQLiteDatabase.loadLibs(context)
        val passphrase = DatabaseKeyStore.getPassphraseBytes(context)
        val factory = SupportFactory(passphrase)
        return Room.databaseBuilder(context, AstroDatabase::class.java, "astrointel_secure.db")
            .openHelperFactory(factory)
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideChartDao(db: AstroDatabase): ChartDao = db.chartDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindChartRepository(impl: ChartRepositoryImpl): ChartRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository
}

@Module
@InstallIn(SingletonComponent::class)
object AnalyticsModule {

    @Provides
    @Singleton
    fun provideAnalytics(): Analytics =
        if (BuildConfig.DEBUG) DebugAnalytics() else NoOpAnalytics()
}
