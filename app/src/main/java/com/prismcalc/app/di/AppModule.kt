package com.prismcalc.app.di

import android.content.Context
import androidx.room.Room
import com.prismcalc.app.data.local.HistoryDao
import com.prismcalc.app.data.local.MemorySlotDao
import com.prismcalc.app.data.local.PreferencesDataStore
import com.prismcalc.app.data.local.PrismCalcDatabase
import com.prismcalc.app.data.repository.HistoryRepositoryImpl
import com.prismcalc.app.data.repository.MemoryRepositoryImpl
import com.prismcalc.app.data.repository.PreferencesRepositoryImpl
import com.prismcalc.app.domain.engine.MathEngine
import com.prismcalc.app.domain.repository.HistoryRepository
import com.prismcalc.app.domain.repository.MemoryRepository
import com.prismcalc.app.domain.repository.PreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @IoDispatcher
    fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PrismCalcDatabase =
        Room.databaseBuilder(
            context,
            PrismCalcDatabase::class.java,
            PrismCalcDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideHistoryDao(database: PrismCalcDatabase): HistoryDao = database.historyDao()

    @Provides
    fun provideMemorySlotDao(database: PrismCalcDatabase): MemorySlotDao = database.memorySlotDao()

    @Provides
    @Singleton
    fun providePreferencesDataStore(@ApplicationContext context: Context): PreferencesDataStore =
        PreferencesDataStore(context)

    @Provides
    @Singleton
    fun provideMathEngine(): MathEngine = MathEngine()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindHistoryRepository(impl: HistoryRepositoryImpl): HistoryRepository

    @Binds
    @Singleton
    abstract fun bindMemoryRepository(impl: MemoryRepositoryImpl): MemoryRepository

    @Binds
    @Singleton
    abstract fun bindPreferencesRepository(impl: PreferencesRepositoryImpl): PreferencesRepository
}
