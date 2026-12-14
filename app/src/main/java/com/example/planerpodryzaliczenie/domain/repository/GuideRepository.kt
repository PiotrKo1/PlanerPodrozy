package com.example.planerpodryzaliczenie.domain.repository

import com.example.planerpodryzaliczenie.domain.model.GuideItem
import com.example.planerpodryzaliczenie.domain.model.GuideSection
import kotlinx.coroutines.flow.Flow

interface GuideRepository {
    suspend fun seedIfEmpty()
    fun observeSection(city: String, section: GuideSection): Flow<List<GuideItem>>
    suspend fun setFavorite(id: String, favorite: Boolean)
}
