package com.focusguard.app.di

import android.content.Context
import androidx.room.Room
import com.focusguard.app.data.local.AppDatabase
import dagger.Module; import dagger.Provides; import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module @InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides @Singleton
    fun provideDb(@ApplicationContext ctx: Context): AppDatabase =
        Room.databaseBuilder(ctx, AppDatabase::class.java, "focusguard.db").build()
    @Provides fun taskDao(db: AppDatabase) = db.taskDao()
    @Provides fun subtaskDao(db: AppDatabase) = db.subtaskDao()
    @Provides fun blockRuleDao(db: AppDatabase) = db.blockRuleDao()
    @Provides fun focusSessionDao(db: AppDatabase) = db.focusSessionDao()
}
