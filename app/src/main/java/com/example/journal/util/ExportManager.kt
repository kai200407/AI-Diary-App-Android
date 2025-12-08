package com.example.journal.util

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.journal.data.local.database.entity.Diary
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 导出管理器 - 负责日记的导出功能
 */
object ExportManager {

    /**
     * 导出格式
     */
    enum class ExportFormat {
        MARKDOWN,
        TEXT
    }

    /**
     * 将日记导出为 Markdown 格式
     */
    fun exportToMarkdown(diary: Diary): String {
        val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val timeFormatter = SimpleDateFormat("HH:mm", Locale.getDefault())

        val sb = StringBuilder()

        // 标题
        sb.appendLine("# ${dateFormatter.format(Date(diary.date))} 的日记")
        sb.appendLine()

        // 生成时间
        sb.appendLine("*生成于 ${timeFormatter.format(Date(diary.createdAt))}*")
        sb.appendLine()

        // 情绪
        if (diary.moodLabel != null && diary.moodScore != null) {
            sb.appendLine("**情绪:** ${diary.moodLabel}（${diary.moodScore}）")
            sb.appendLine()
        }

        // 日记正文
        sb.appendLine("## 日记内容")
        sb.appendLine()
        sb.appendLine(diary.content)
        sb.appendLine()

        // 待办清单
        if (!diary.todoRaw.isNullOrBlank()) {
            sb.appendLine("## 待办清单")
            sb.appendLine()
            diary.todoRaw.lineSequence()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .forEach { todo ->
                    sb.appendLine("- [ ] $todo")
                }
            sb.appendLine()
        }

        return sb.toString()
    }

    /**
     * 将日记导出为纯文本格式
     */
    fun exportToText(diary: Diary): String {
        val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val timeFormatter = SimpleDateFormat("HH:mm", Locale.getDefault())

        val sb = StringBuilder()

        // 标题
        sb.appendLine("===== ${dateFormatter.format(Date(diary.date))} 的日记 =====")
        sb.appendLine()

        // 生成时间
        sb.appendLine("生成于 ${timeFormatter.format(Date(diary.createdAt))}")
        sb.appendLine()

        // 情绪
        if (diary.moodLabel != null && diary.moodScore != null) {
            sb.appendLine("情绪: ${diary.moodLabel}（${diary.moodScore}）")
            sb.appendLine()
        }

        // 日记正文
        sb.appendLine("----- 日记内容 -----")
        sb.appendLine()
        sb.appendLine(diary.content)
        sb.appendLine()

        // 待办清单
        if (!diary.todoRaw.isNullOrBlank()) {
            sb.appendLine("----- 待办清单 -----")
            sb.appendLine()
            diary.todoRaw.lineSequence()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .forEach { todo ->
                    sb.appendLine("□ $todo")
                }
            sb.appendLine()
        }

        return sb.toString()
    }

    /**
     * 批量导出多篇日记
     */
    fun exportMultiple(diaries: List<Diary>, format: ExportFormat): String {
        val sb = StringBuilder()

        when (format) {
            ExportFormat.MARKDOWN -> {
                sb.appendLine("# AI 日记导出")
                sb.appendLine()
                sb.appendLine("共 ${diaries.size} 篇日记")
                sb.appendLine()
                sb.appendLine("---")
                sb.appendLine()

                diaries.forEach { diary ->
                    sb.appendLine(exportToMarkdown(diary))
                    sb.appendLine("---")
                    sb.appendLine()
                }
            }
            ExportFormat.TEXT -> {
                sb.appendLine("========== AI 日记导出 ==========")
                sb.appendLine()
                sb.appendLine("共 ${diaries.size} 篇日记")
                sb.appendLine()

                diaries.forEach { diary ->
                    sb.appendLine(exportToText(diary))
                    sb.appendLine("================================")
                    sb.appendLine()
                }
            }
        }

        return sb.toString()
    }

    /**
     * 保存文件到 Downloads 文件夹
     * 返回保存的文件 URI
     */
    fun saveToDownloads(context: Context, content: String, fileName: String): Uri? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+ 使用 MediaStore
            val contentValues = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, getMimeType(fileName))
                put(MediaStore.Downloads.IS_PENDING, 1)
            }

            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)

            uri?.let {
                try {
                    resolver.openOutputStream(it)?.use { outputStream ->
                        outputStream.write(content.toByteArray())
                    }
                    contentValues.clear()
                    contentValues.put(MediaStore.Downloads.IS_PENDING, 0)
                    resolver.update(uri, contentValues, null, null)
                    uri
                } catch (e: IOException) {
                    resolver.delete(uri, null, null)
                    null
                }
            }
        } else {
            // Android 9 及以下使用传统文件存储
            try {
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                val file = File(downloadsDir, fileName)
                FileOutputStream(file).use { it.write(content.toByteArray()) }
                Uri.fromFile(file)
            } catch (e: IOException) {
                null
            }
        }
    }

    private fun getMimeType(fileName: String): String {
        return when {
            fileName.endsWith(".md") -> "text/markdown"
            fileName.endsWith(".txt") -> "text/plain"
            else -> "text/plain"
        }
    }

    /**
     * 生成导出文件名
     */
    fun generateFileName(diary: Diary, format: ExportFormat): String {
        val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dateStr = dateFormatter.format(Date(diary.date))
        val extension = if (format == ExportFormat.MARKDOWN) "md" else "txt"
        return "diary_${dateStr}.$extension"
    }

    /**
     * 生成批量导出文件名
     */
    fun generateBatchFileName(format: ExportFormat): String {
        val dateFormatter = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
        val timestamp = dateFormatter.format(Date())
        val extension = if (format == ExportFormat.MARKDOWN) "md" else "txt"
        return "diary_export_${timestamp}.$extension"
    }
}
