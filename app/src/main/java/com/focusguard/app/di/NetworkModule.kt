package com.focusguard.app.di

import com.focusguard.app.BuildConfig
import com.focusguard.app.data.remote.AiApiService
import dagger.Module; import dagger.Provides; import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module @InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides @Singleton
    fun provideOkHttp(): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply { level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE })
        .addInterceptor { chain -> chain.proceed(chain.request().newBuilder().addHeader("Authorization", "Bearer ${BuildConfig.AI_API_KEY}").build()) }
        .connectTimeout(30, TimeUnit.SECONDS).readTimeout(60, TimeUnit.SECONDS).build()
    @Provides @Singleton
    fun provideRetrofit(ok: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl("https://api.openai.com/").client(ok).addConverterFactory(GsonConverterFactory.create()).build()
    @Provides @Singleton
    fun provideAiService(r: Retrofit): AiApiService = r.create(AiApiService::class.java)
}
