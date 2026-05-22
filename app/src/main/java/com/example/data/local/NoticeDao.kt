package com.example.data.local

import androidx.room.*
import com.example.data.model.Notice
import kotlinx.coroutines.flow.Flow

@Dao
interface NoticeDao {
    @Query("SELECT * FROM notices ORDER BY id DESC")
    fun getAllNoticesFlow(): Flow<List<Notice>>

    @Query("SELECT * FROM notices")
    suspend fun getAllNotices(): List<Notice>

    @Query("SELECT * FROM notices WHERE isBookmarked = 1 ORDER BY id DESC")
    fun getBookmarkedNoticesFlow(): Flow<List<Notice>>

    @Query("SELECT COUNT(*) FROM notices")
    suspend fun getNoticeCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotices(notices: List<Notice>)

    @Update
    suspend fun updateNotice(notice: Notice)

    @Query("UPDATE notices SET isBookmarked = :isBookmarked WHERE id = :id")
    suspend fun updateBookmarkStatus(id: Int, isBookmarked: Boolean)
}
