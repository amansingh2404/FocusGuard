package com.focusguard.app.di

import android.content.Context
import android.content.pm.PackageManager
import androidx.work.WorkManager
import com.focusguard.app.common.SystemTimeProvider
import com.focusguard.app.common.TimeProvider
import dagger.Binds; import dagger.Module; import dagger.Provides; import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier @Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

@Module @InstallIn(SingletonComponent::class)
abstract class AppModule {
    @Binds @Singleton abstract fun bindTimeProvider(impl: SystemTimeProvider): TimeProvider
    companion object {
        @Provides @IoDispatcher fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO
        @Provides @Singleton fun provideWorkManager(@ApplicationContext ctx: Context): WorkManager = WorkManager.getInstance(ctx)
        @Provides fun providePackageManager(@ApplicationContext ctx: Context): PackageManager = ctx.packageManager
    }
}
