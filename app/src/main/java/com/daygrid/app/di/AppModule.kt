package com.daygrid.app.di

import android.content.Context
import androidx.room.Room
import com.daygrid.app.core.SystemTimeProvider
import com.daygrid.app.core.TimeProvider
import com.daygrid.app.data.db.AppDatabase
import com.daygrid.app.data.db.EntryDao
import com.daygrid.app.data.db.HabitDao
import dagger.Binds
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
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "daygrid.db")
            .addMigrations(*AppDatabase.ALL_MIGRATIONS)
            .build()

    @Provides
    fun provideHabitDao(db: AppDatabase): HabitDao = db.habitDao()

    @Provides
    fun provideEntryDao(db: AppDatabase): EntryDao = db.entryDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class TimeModule {

    @Binds
    @Singleton
    abstract fun bindTimeProvider(impl: SystemTimeProvider): TimeProvider
}
