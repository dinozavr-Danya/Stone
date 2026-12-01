package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.net.URL

class QuizLoadingActivity : AppCompatActivity() {

    private val quizSheetsUrl = "https://docs.google.com/spreadsheets/d/1tdn3zSU5oCPmsNJECXW1B3Vy0nsXkopIS1lKzXKiioU/gviz/tq?tqx=out:csv&sheet=Квиз"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz_loading)

        loadQuizQuestions()
    }

    private fun loadQuizQuestions() {
        CoroutineScope(Dispatchers.IO).launch {
            val csvFromNetwork = try {
                URL(quizSheetsUrl).readText()
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }

            // Успешную выгрузку сохраняем, чтобы вопросы остались после выхода из приложения
            if (!csvFromNetwork.isNullOrBlank()) {
                DataCache.save(this@QuizLoadingActivity, DataCache.QUIZ_FILE, csvFromNetwork)
            }
            val csvData = if (!csvFromNetwork.isNullOrBlank()) {
                csvFromNetwork
            } else {
                DataCache.load(this@QuizLoadingActivity, DataCache.QUIZ_FILE)
            }

            val questionsFromSheet = csvData?.let { parseQuestionsFromCsv(it) } ?: emptyList()

            Handler(Looper.getMainLooper()).postDelayed({
                if (questionsFromSheet.isNotEmpty()) {
                    val intent = Intent(this@QuizLoadingActivity, QuizQuestionActivity::class.java)
                    intent.putExtra("questions", ArrayList(questionsFromSheet))
                    intent.putExtra("source", "google_sheets")
                    startActivity(intent)
                    Toast.makeText(this@QuizLoadingActivity, "Загружено ${questionsFromSheet.size} вопросов", Toast.LENGTH_SHORT).show()
                } else {
                    // Нет ни сети, ни сохранённых данных — используем тестовые вопросы
                    showTestQuestions()
                }
                finish()
            }, 2000)
        }
    }

    private fun showTestQuestions() {
        val testQuestions = listOf(
            Question(
                1,
                "Какой минерал является самым твердым в природе?",
                "https://upload.wikimedia.org/wikipedia/commons/6/6f/Diamond.jpg",
                "Кварц",
                "Алмаз",
                "Корунд",
                "Топаз",
                2
            ),
            Question(
                2,
                "Какого цвета обычно бывает аметист?",
                "https://upload.wikimedia.org/wikipedia/commons/7/7e/Amethyst._Magaliesburg%2C_South_Africa.jpg",
                "Красный",
                "Зеленый",
                "Фиолетовый",
                "Желтый",
                3
            ),
            Question(
                3,
                "Из какого химического соединения состоит кварц?",
                "https://upload.wikimedia.org/wikipedia/commons/2/2c/Quartz_o_0015.jpg",
                "Карбонат кальция",
                "Диоксид кремния",
                "Оксид алюминия",
                "Сульфид железа",
                2
            ),
            Question(
                4,
                "Какой минерал известен как 'зеленый лед'?",
                "https://upload.wikimedia.org/wikipedia/commons/4/4d/Emerald_-_Muzo%2C_Boyaca%2C_Colombia.jpg",
                "Изумруд",
                "Малахит",
                "Нефрит",
                "Хризолит",
                1
            ),
            Question(
                5,
                "Какой минерал образует сталактиты в пещерах?",
                "https://upload.wikimedia.org/wikipedia/commons/c/c9/Calcite-%28cave_popcorn%29.jpg",
                "Гипс",
                "Кальцит",
                "Галит",
                "Кварц",
                2
            )
        )

        val intent = Intent(this, QuizQuestionActivity::class.java)
        intent.putExtra("questions", ArrayList(testQuestions))
        intent.putExtra("source", "test_data")
        startActivity(intent)
        Toast.makeText(this, "Используются тестовые вопросы", Toast.LENGTH_SHORT).show()
    }

    private fun parseQuestionsFromCsv(csvData: String): List<Question> {
        val questions = mutableListOf<Question>()
        val lines = csvData.split("\n")

        // Проверяем что есть данные кроме заголовка
        if (lines.size <= 1) {
            return questions // Пустой лист
        }

        for (i in 1 until lines.size) {
            val line = lines[i].trim()
            if (line.isNotEmpty()) {
                val columns = parseCsvLine(line)

                if (columns.size >= 7) {
                    try {
                        val question = Question(
                            id = i,
                            question = columns[0].trim(),
                            imageUrl = columns[1].trim(),
                            option1 = columns[2].trim(),
                            option2 = columns[3].trim(),
                            option3 = columns[4].trim(),
                            option4 = columns[5].trim(),
                            correctAnswer = columns[6].trim().toIntOrNull() ?: 1
                        )
                        // Проверяем что вопрос не пустой
                        if (question.question.isNotEmpty() && question.question != "Вопрос") {
                            questions.add(question)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
        return questions
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        var current = StringBuilder()
        var inQuotes = false

        for (char in line) {
            when {
                char == '"' -> inQuotes = !inQuotes
                char == ',' && !inQuotes -> {
                    result.add(current.toString())
                    current = StringBuilder()
                }
                else -> current.append(char)
            }
        }
        result.add(current.toString())
        return result
    }
}