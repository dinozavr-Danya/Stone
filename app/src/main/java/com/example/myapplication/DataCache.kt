package com.example.myapplication

import android.content.Context
import java.io.File

/**
 * Локальное хранилище данных, загруженных из Google Таблиц.
 * Позволяет показывать выставку и квиз без интернета — последняя
 * успешная выгрузка сохраняется в приватных файлах приложения.
 */
object DataCache {

    const val MINERALS_FILE = "minerals.csv"
    const val QUIZ_FILE = "quiz.csv"

    /** Сохраняет CSV во внутреннее хранилище приложения. */
    fun save(context: Context, fileName: String, csv: String) {
        try {
            context.openFileOutput(fileName, Context.MODE_PRIVATE).use { output ->
                output.write(csv.toByteArray())
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /** Возвращает сохранённый CSV или null, если данных ещё нет. */
    fun load(context: Context, fileName: String): String? {
        val file = File(context.filesDir, fileName)
        if (!file.exists()) return null
        return try {
            file.readText()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
