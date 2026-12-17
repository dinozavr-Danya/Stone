package com.example.myapplication

import android.content.Context
import java.io.File


object DataCache {

    const val MINERALS_FILE = "minerals.csv"
    const val QUIZ_FILE = "quiz.csv"


    fun save(context: Context, fileName: String, csv: String) {
        try {
            context.openFileOutput(fileName, Context.MODE_PRIVATE).use { output ->
                output.write(csv.toByteArray())
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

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
