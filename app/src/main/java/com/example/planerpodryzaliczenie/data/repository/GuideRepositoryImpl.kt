package com.example.planerpodryzaliczenie.data.repository

import android.content.Context
import com.example.planerpodryzaliczenie.data.local.GuideItemDto
import com.example.planerpodryzaliczenie.data.local.dao.GuideDao
import com.example.planerpodryzaliczenie.data.local.toDomain
import com.example.planerpodryzaliczenie.data.local.toEntity
import com.example.planerpodryzaliczenie.domain.model.GuideItem
import com.example.planerpodryzaliczenie.domain.model.GuideSection
import com.example.planerpodryzaliczenie.domain.repository.GuideRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import javax.inject.Inject

class GuideRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val guideDao: GuideDao
) : GuideRepository {

    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun seedIfEmpty() {
        if (guideDao.count() > 0) return
        val items = withContext(Dispatchers.IO) {
            val text = context.assets.open("guide.json").bufferedReader().use { it.readText() }
            json.decodeFromString<List<GuideItemDto>>(text)
        }
        guideDao.upsertAll(items.map { it.toEntity() })
    }

    override fun observeSection(city: String, section: GuideSection): Flow<List<GuideItem>> =
        guideDao.observeSection(city, section).map { list -> list.map { it.toDomain() } }

    override suspend fun setFavorite(id: String, favorite: Boolean) {
        guideDao.setFavorite(id, favorite)
    }
}
