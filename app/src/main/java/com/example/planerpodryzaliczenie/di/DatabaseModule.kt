package com.example.planerpodryzaliczenie.di

import android.content.Context
import androidx.room.Room
import com.example.planerpodryzaliczenie.data.local.AppDatabase
import com.example.planerpodryzaliczenie.data.local.dao.GuideDao
import com.example.planerpodryzaliczenie.data.local.dao.PlaceDao
import com.example.planerpodryzaliczenie.data.local.dao.RouteDao
import com.example.planerpodryzaliczenie.data.local.dao.TripDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "travel.db").build()

    @Provides
    fun provideTripDao(db: AppDatabase): TripDao = db.tripDao()

    @Provides
    fun providePlaceDao(db: AppDatabase): PlaceDao = db.placeDao()

    @Provides
    fun provideRouteDao(db: AppDatabase): RouteDao = db.routeDao()

    @Provides
    fun provideGuideDao(db: AppDatabase): GuideDao = db.guideDao()
}
