package com.example.planerpodryzaliczenie.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.planerpodryzaliczenie.data.local.entity.GuideItemEntity
import com.example.planerpodryzaliczenie.domain.model.GuideSection
import kotlinx.coroutines.flow.Flow

@Dao
interface GuideDao {
    @Query("SELECT * FROM guide_items WHERE city = :city AND section = :section ORDER BY title")
    fun observeSection(city: String, section: GuideSection): Flow<List<GuideItemEntity>>

    @Query("SELECT COUNT(*) FROM guide_items")
    suspend fun count(): Int

    @Upsert
    suspend fun upsertAll(items: List<GuideItemEntity>)

    @Query("UPDATE guide_items SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: String, favorite: Boolean)
}
