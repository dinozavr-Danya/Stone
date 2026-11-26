package com.example.myapplication

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton

class QuizQuestionActivity : AppCompatActivity() {

    private lateinit var tvQuizProgress: TextView
    private lateinit var pbQuizProgress: ProgressBar
    private lateinit var tvQuizQuestion: TextView
    private lateinit var ivQuizImage: ImageView
    private lateinit var btnQuizOption1: MaterialButton
    private lateinit var btnQuizOption2: MaterialButton
    private lateinit var btnQuizOption3: MaterialButton
    private lateinit var btnQuizOption4: MaterialButton
    private lateinit var btnQuizNext: MaterialButton

    private var questions: List<Question> = emptyList()
    private var currentQuestionIndex = 0
    private var selectedAnswer = 0
    private var score = 0

    // Список для хранения ответов пользователя
    private val userAnswers = mutableListOf<Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz_question)

        questions = intent.getSerializableExtra("questions") as? List<Question> ?: emptyList()

        initViews()
        setupClickListeners()

        if (questions.isNotEmpty()) {
            showQuestion()
        } else {
            finish()
        }
    }

    private fun initViews() {
        tvQuizProgress = findViewById(R.id.tvQuizProgress)
        pbQuizProgress = findViewById(R.id.pbQuizProgress)
        tvQuizQuestion = findViewById(R.id.tvQuizQuestion)
        ivQuizImage = findViewById(R.id.ivQuizImage)
        btnQuizOption1 = findViewById(R.id.btnQuizOption1)
        btnQuizOption2 = findViewById(R.id.btnQuizOption2)
        btnQuizOption3 = findViewById(R.id.btnQuizOption3)
        btnQuizOption4 = findViewById(R.id.btnQuizOption4)
        btnQuizNext = findViewById(R.id.btnQuizNext)

        pbQuizProgress.max = questions.size
    }

    private fun setupClickListeners() {
        btnQuizOption1.setOnClickListener { onAnswerSelected(1) }
        btnQuizOption2.setOnClickListener { onAnswerSelected(2) }
        btnQuizOption3.setOnClickListener { onAnswerSelected(3) }
        btnQuizOption4.setOnClickListener { onAnswerSelected(4) }

        btnQuizNext.setOnClickListener {
            if (currentQuestionIndex < questions.size - 1) {
                currentQuestionIndex++
                showQuestion()
                resetOptions()
            } else {
                finishQuiz()
            }
        }
    }

    private fun showQuestion() {
        val question = questions[currentQuestionIndex]

        tvQuizProgress.text = "Вопрос ${currentQuestionIndex + 1}/${questions.size}"
        pbQuizProgress.progress = currentQuestionIndex + 1
        tvQuizQuestion.text = question.question

        if (question.imageUrl.isNotEmpty() && question.imageUrl != "null") {
            ivQuizImage.visibility = ImageView.VISIBLE
            Glide.with(this)
                .load(question.imageUrl)
                .into(ivQuizImage)
        } else {
            ivQuizImage.visibility = ImageView.GONE
        }

        btnQuizOption1.text = question.option1
        btnQuizOption2.text = question.option2
        btnQuizOption3.text = question.option3
        btnQuizOption4.text = question.option4

        // Добавьте эти строки для переноса текста на кнопках
        btnQuizOption1.setSingleLine(false)
        btnQuizOption2.setSingleLine(false)
        btnQuizOption3.setSingleLine(false)
        btnQuizOption4.setSingleLine(false)

        btnQuizOption1.setMaxLines(3)
        btnQuizOption2.setMaxLines(3)
        btnQuizOption3.setMaxLines(3)
        btnQuizOption4.setMaxLines(3)

        btnQuizNext.text = if (currentQuestionIndex == questions.size - 1) "Закончить" else "Далее"
    }

    private fun onAnswerSelected(selectedOption: Int) {
        selectedAnswer = selectedOption
        btnQuizNext.isEnabled = true

        // Сбрасываем все кнопки к обычному состоянию
        resetOptionsAppearance()

        // Подсвечиваем выбранную кнопку
        when (selectedOption) {
            1 -> {
                btnQuizOption1.strokeColor = ColorStateList.valueOf(Color.parseColor("#FF0000"))
                btnQuizOption1.strokeWidth = 3
                btnQuizOption1.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#2A1A1A"))
            }
            2 -> {
                btnQuizOption2.strokeColor = ColorStateList.valueOf(Color.parseColor("#FF0000"))
                btnQuizOption2.strokeWidth = 3
                btnQuizOption2.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#2A1A1A"))
            }
            3 -> {
                btnQuizOption3.strokeColor = ColorStateList.valueOf(Color.parseColor("#FF0000"))
                btnQuizOption3.strokeWidth = 3
                btnQuizOption3.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#2A1A1A"))
            }
            4 -> {
                btnQuizOption4.strokeColor = ColorStateList.valueOf(Color.parseColor("#FF0000"))
                btnQuizOption4.strokeWidth = 3
                btnQuizOption4.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#2A1A1A"))
            }
        }

        // Проверяем ответ
        val currentQuestion = questions[currentQuestionIndex]
        if (selectedOption == currentQuestion.correctAnswer) {
            score++
        }

        // Сохраняем ответ пользователя
        if (currentQuestionIndex >= userAnswers.size) {
            userAnswers.add(selectedOption)
        } else {
            userAnswers[currentQuestionIndex] = selectedOption
        }
    }

    private fun resetOptionsAppearance() {
        // Возвращаем всем кнопкам обычный вид
        val optionButtons = listOf(btnQuizOption1, btnQuizOption2, btnQuizOption3, btnQuizOption4)
        optionButtons.forEach { button ->
            button.strokeColor = ColorStateList.valueOf(Color.parseColor("#333333"))
            button.strokeWidth = 1
            button.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#1A1A1A"))
        }
    }

    private fun resetOptions() {
        resetOptionsAppearance()
        selectedAnswer = 0
        btnQuizNext.isEnabled = false
    }

    private fun finishQuiz() {
        val intent = Intent(this, QuizResultsActivity::class.java)
        intent.putExtra("score", score)
        intent.putExtra("total", questions.size)

        // Передаем вопросы и ответы пользователя
        val questionList = ArrayList(questions)
        intent.putExtra("questions", questionList)
        intent.putIntegerArrayListExtra("userAnswers", ArrayList(userAnswers))

        startActivity(intent)
        finish()
    }
}