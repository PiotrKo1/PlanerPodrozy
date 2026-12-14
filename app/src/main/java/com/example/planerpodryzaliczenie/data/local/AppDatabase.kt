package com.example.planerpodryzaliczenie.data.local

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.planerpodryzaliczenie.data.local.dao.GuideDao
import com.example.planerpodryzaliczenie.data.local.dao.PlaceDao
import com.example.planerpodryzaliczenie.data.local.dao.RouteDao
import com.example.planerpodryzaliczenie.data.local.dao.TripDao
import com.example.planerpodryzaliczenie.data.local.entity.GuideItemEntity
import com.example.planerpodryzaliczenie.data.local.entity.PlaceEntity
import com.example.planerpodryzaliczenie.data.local.entity.RouteEntity
import com.example.planerpodryzaliczenie.data.local.entity.TripEntity

@Database(
    entities = [TripEntity::class, PlaceEntity::class, RouteEntity::class, GuideItemEntity::class],
    version = 2,
    exportSchema = true,
    autoMigrations = [AutoMigration(from = 1, to = 2)]
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tripDao(): TripDao
    abstract fun placeDao(): PlaceDao
    abstract fun routeDao(): RouteDao
    abstract fun guideDao(): GuideDao
}
