package com.example.notesapp.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ConfigModule {

    @Provides
    @Singleton
    @Named("baseUrl")
    fun provideBaseUrl(): String = "https://api.example.com/v1/"

    @Provides
    @Singleton
    @Named("apiTimeout")
    fun provideApiTimeout(): Long = 30_000L

    @Provides
    @Singleton
    @Named("enableLogging")
    fun provideEnableLogging(): Boolean = true
}