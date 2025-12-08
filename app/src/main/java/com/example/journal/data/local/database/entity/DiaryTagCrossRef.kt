package com.example.journal.data.local.database.entity

import androidx.room.Entity

/**
 * 日记与标签的多对多关联表
 */
@Entity(
    tableName = "diary_tag_cross_ref",
    primaryKeys = ["diaryId", "tagId"]
)
data class DiaryTagCrossRef(
    val diaryId: Long,
    val tagId: Long
)
