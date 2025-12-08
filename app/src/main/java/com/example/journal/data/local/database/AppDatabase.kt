package com.example.journal.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.journal.data.local.database.dao.DiaryDao
import com.example.journal.data.local.database.dao.NoteDao
import com.example.journal.data.local.database.dao.TagDao
import com.example.journal.data.local.database.dao.TodoDao
import com.example.journal.data.local.database.entity.Diary
import com.example.journal.data.local.database.entity.DiaryTagCrossRef
import com.example.journal.data.local.database.entity.Note
import com.example.journal.data.local.database.entity.Tag
import com.example.journal.data.local.database.entity.Todo

@Database(
    entities = [Note::class, Diary::class, Tag::class, DiaryTagCrossRef::class, Todo::class],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun diaryDao(): DiaryDao
    abstract fun tagDao(): TagDao
    abstract fun todoDao(): TodoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "journal_database"
                )
                    .fallbackToDestructiveMigration() // 开发阶段使用，任何版本不匹配都会重建数据库
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

