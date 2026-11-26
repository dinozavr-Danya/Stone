package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class QuizResultsActivity : AppCompatActivity() {

    private lateinit var tvQuizScore: TextView
    private lateinit var tvQuizMessage: TextView
    private lateinit var btnQuizToMenu: Button
    private lateinit var btnQuizRestart: Button
    private lateinit var btnShowAnswers: Button

    private var questions: List<Question> = emptyList()
    private var userAnswers: List<Int> = emptyList()
    private var score = 0
    private var total = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz_results)

        questions = intent.getSerializableExtra("questions") as? List<Question> ?: emptyList()
        userAnswers = intent.getIntegerArrayListExtra("userAnswers") ?: arrayListOf()
        score = intent.getIntExtra("score", 0)
        total = intent.getIntExtra("total", 0)

        initViews()
        setupClickListeners()
        showResults()
    }

    private fun initViews() {
        tvQuizScore = findViewById(R.id.tvQuizScore)
        tvQuizMessage = findViewById(R.id.tvQuizMessage)
        btnQuizToMenu = findViewById(R.id.btnQuizToMenu)
        btnQuizRestart = findViewById(R.id.btnQuizRestart)
        btnShowAnswers = findViewById(R.id.btnShowAnswers)
    }

    private fun setupClickListeners() {
        btnQuizToMenu.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }

        btnQuizRestart.setOnClickListener {
            val intent = Intent(this, QuizLoadingActivity::class.java)
            startActivity(intent)
            finish()
        }

        btnShowAnswers.setOnClickListener {
            showAnswersDialog()
        }
    }

    private fun showResults() {
        tvQuizScore.text = "$score/$total"

        val message = when {
            score == total -> "Отличный результат! Ты настоящий эксперт по минералам! 🎉"
            score >= total * 0.7 -> "Хороший результат! Ты хорошо разбираешься в минералах! 👍"
            score >= total * 0.5 -> "Неплохой результат! Продолжай изучать минералы! 💪"
            else -> "Не расстраивайся! Попробуй еще раз и узнаешь больше о минералах! 🌟"
        }

        tvQuizMessage.text = "$message\n\nПодойди к организатору за своим призом"
    }

    private fun showAnswersDialog() {
        if (questions.isEmpty() || userAnswers.isEmpty()) {
            Toast.makeText(this, "Нет данных об ответах", Toast.LENGTH_SHORT).show()
            return
        }

        // Создаем диалог
        val dialog = AlertDialog.Builder(this)
        val dialogView = layoutInflater.inflate(R.layout.dialog_answers, null)

        val answersContainer = dialogView.findViewById<LinearLayout>(R.id.answersContainer)
        val btnClose = dialogView.findViewById<Button>(R.id.btnCloseAnswers)

        // Заполняем контейнер ответами
        for (i in questions.indices) {
            val question = questions[i]
            val userAnswer = if (i < userAnswers.size) userAnswers[i] else 0
            val correctAnswer = question.correctAnswer

            // Создаем элемент для вопроса
            val answerView = layoutInflater.inflate(R.layout.item_answer_result, null)

            val tvQuestionNumber = answerView.findViewById<TextView>(R.id.tvQuestionNumber)
            val tvQuestionText = answerView.findViewById<TextView>(R.id.tvQuestionText)
            val tvUserAnswer = answerView.findViewById<TextView>(R.id.tvUserAnswer)
            val tvCorrectAnswer = answerView.findViewById<TextView>(R.id.tvCorrectAnswer)
            val viewDivider = answerView.findViewById<View>(R.id.viewDivider)

            tvQuestionNumber.text = "Вопрос ${i + 1}:"
            tvQuestionText.text = question.question

            // Получаем текст ответа пользователя
            val userAnswerText = when (userAnswer) {
                1 -> question.option1
                2 -> question.option2
                3 -> question.option3
                4 -> question.option4
                else -> "Не отвечен"
            }

            // Получаем текст правильного ответа
            val correctAnswerText = when (correctAnswer) {
                1 -> question.option1
                2 -> question.option2
                3 -> question.option3
                4 -> question.option4
                else -> "Неизвестно"
            }

            tvUserAnswer.text = "Ваш ответ: $userAnswerText"
            tvCorrectAnswer.text = "Правильный ответ: $correctAnswerText"

            // Подсвечиваем правильность ответа
            if (userAnswer == correctAnswer) {
                tvUserAnswer.setTextColor(getColor(android.R.color.holo_green_dark))
                tvCorrectAnswer.setTextColor(getColor(android.R.color.holo_green_dark))
            } else {
                tvUserAnswer.setTextColor(getColor(android.R.color.holo_red_dark))
                tvCorrectAnswer.setTextColor(getColor(android.R.color.holo_green_dark))
            }

            // Убираем разделитель у последнего вопроса
            if (i == questions.size - 1) {
                viewDivider.visibility = View.GONE
            }

            answersContainer.addView(answerView)
        }

        dialog.setView(dialogView)
        val alertDialog = dialog.create()
        alertDialog.show()
        alertDialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        btnClose.setOnClickListener {
            alertDialog.dismiss()
        }
    }
}