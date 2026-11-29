package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val key: String, // "surah:ayah"
    val surahNumber: Int,
    val ayahNumber: Int,
    val pageNumber: Int,
    val surahNameAr: String,
    val ayahSnippet: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: String, // "TYPE:itemId"
    val type: String, // "AYAH", "HADITH", "DUA", "DHIKR"
    val title: String,
    val content: String,
    val subtitle: String,
    val surahNumber: Int = 0,
    val ayahNumber: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasbih_counts")
data class TasbihEntity(
    @PrimaryKey val phraseId: String,
    val currentCount: Int = 0,
    val totalCount: Long = 0L,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "downloaded_surahs")
data class DownloadedSurahEntity(
    @PrimaryKey val id: String, // "reciterId:surahNumber"
    val reciterId: String,
    val surahNumber: Int,
    val ayahCount: Int,
    val localFolderPath: String,
    val downloadedAt: Long = System.currentTimeMillis()
)
