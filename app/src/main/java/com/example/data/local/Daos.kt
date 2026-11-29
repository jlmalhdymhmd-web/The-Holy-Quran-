package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun getAllBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE `key` = :key")
    suspend fun deleteBookmark(key: String)
}

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites ORDER BY createdAt DESC")
    fun getAllFavorites(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE id = :id")
    suspend fun deleteFavorite(id: String)
}

@Dao
interface TasbihDao {
    @Query("SELECT * FROM tasbih_counts")
    fun getAllCounts(): Flow<List<TasbihEntity>>

    @Query("SELECT * FROM tasbih_counts WHERE phraseId = :phraseId LIMIT 1")
    suspend fun getByPhraseId(phraseId: String): TasbihEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: TasbihEntity)
}

@Dao
interface DownloadedSurahDao {
    @Query("SELECT * FROM downloaded_surahs")
    fun getAllDownloaded(): Flow<List<DownloadedSurahEntity>>

    @Query("SELECT * FROM downloaded_surahs WHERE reciterId = :reciterId AND surahNumber = :surahNumber LIMIT 1")
    suspend fun getDownloaded(reciterId: String, surahNumber: Int): DownloadedSurahEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: DownloadedSurahEntity)

    @Query("DELETE FROM downloaded_surahs WHERE id = :id")
    suspend fun delete(id: String)
}
