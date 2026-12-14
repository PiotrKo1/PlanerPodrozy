package com.example.planerpodryzaliczenie.di

import com.example.planerpodryzaliczenie.data.repository.GuideRepositoryImpl
import com.example.planerpodryzaliczenie.data.repository.RouteRepositoryImpl
import com.example.planerpodryzaliczenie.data.repository.TripRepositoryImpl
import com.example.planerpodryzaliczenie.data.share.TripShareRepository
import com.example.planerpodryzaliczenie.data.share.TripShareRepositoryImpl
import com.example.planerpodryzaliczenie.domain.repository.GuideRepository
import com.example.planerpodryzaliczenie.domain.repository.RouteRepository
import com.example.planerpodryzaliczenie.domain.repository.TripRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindTripRepository(impl: TripRepositoryImpl): TripRepository

    @Binds
    @Singleton
    abstract fun bindGuideRepository(impl: GuideRepositoryImpl): GuideRepository

    @Binds
    @Singleton
    abstract fun bindRouteRepository(impl: RouteRepositoryImpl): RouteRepository

    @Binds
    @Singleton
    abstract fun bindTripShareRepository(impl: TripShareRepositoryImpl): TripShareRepository
}
