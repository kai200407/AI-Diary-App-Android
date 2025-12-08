package com.example.journal.data.local.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.journal.data.local.database.entity.Tag
import com.example.journal.data.local.database.entity.DiaryTagCrossRef
import kotlinx.coroutines.flow.Flow

@Dao
interface TagDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTag(tag: Tag): Long

    @Update
    suspend fun updateTag(tag: Tag)

    @Delete
    suspend fun deleteTag(tag: Tag)

    @Query("SELECT * FROM tags ORDER BY name ASC")
    fun getAllTags(): Flow<List<Tag>>

    @Query("SELECT * FROM tags WHERE id = :tagId")
    fun getTagById(tagId: Long): Flow<Tag?>

    @Query("SELECT * FROM tags WHERE name = :name LIMIT 1")
    suspend fun getTagByName(name: String): Tag?

    // 关联操作
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDiaryTagCrossRef(crossRef: DiaryTagCrossRef)

    @Delete
    suspend fun deleteDiaryTagCrossRef(crossRef: DiaryTagCrossRef)

    @Query("DELETE FROM diary_tag_cross_ref WHERE diaryId = :diaryId")
    suspend fun deleteAllTagsForDiary(diaryId: Long)

    @Query("""
        SELECT t.* FROM tags t
        INNER JOIN diary_tag_cross_ref dtc ON t.id = dtc.tagId
        WHERE dtc.diaryId = :diaryId
    """)
    fun getTagsForDiary(diaryId: Long): Flow<List<Tag>>

    @Query("""
        SELECT d.* FROM diaries d
        INNER JOIN diary_tag_cross_ref dtc ON d.id = dtc.diaryId
        WHERE dtc.tagId = :tagId
        ORDER BY d.date DESC
    """)
    fun getDiariesForTag(tagId: Long): Flow<List<com.example.journal.data.local.database.entity.Diary>>
}
