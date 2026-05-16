package com.focusguard.app.di

import com.focusguard.app.data.repository.*
import com.focusguard.app.domain.repository.*
import dagger.Binds; import dagger.Module; import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module @InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton abstract fun bindTaskRepo(impl: TaskRepositoryImpl): TaskRepository
    @Binds @Singleton abstract fun bindBlockingRepo(impl: BlockingRepositoryImpl): BlockingRepository
    @Binds @Singleton abstract fun bindAiRepo(impl: AiRepositoryImpl): AiRepository
    @Binds @Singleton abstract fun bindAnalyticsRepo(impl: AnalyticsRepositoryImpl): AnalyticsRepository
}
