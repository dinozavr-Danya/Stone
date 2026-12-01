package com.example.myapplication

import android.content.Intent
import android.content.res.ColorStateList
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
    private var answered = false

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
        // После ответа сразу показываем правильный вариант, повторный выбор запрещён
        if (answered) return
        answered = true

        selectedAnswer = selectedOption
        btnQuizNext.isEnabled = true

        val currentQuestion = questions[currentQuestionIndex]
        val correctOption = currentQuestion.correctAnswer

        optionButtons().forEachIndexed { index, button ->
            val optionNumber = index + 1
            when {
                optionNumber == correctOption -> styleOption(button, R.color.answer_correct)
                optionNumber == selectedOption -> styleOption(button, R.color.answer_wrong)
                else -> styleOptionDefault(button)
            }
        }

        if (selectedOption == correctOption) {
            score++
            Toast.makeText(this, "Верно!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Правильный ответ подсвечен зелёным", Toast.LENGTH_SHORT).show()
        }

        // Сохраняем ответ пользователя
        if (currentQuestionIndex >= userAnswers.size) {
            userAnswers.add(selectedOption)
        } else {
            userAnswers[currentQuestionIndex] = selectedOption
        }
    }

    private fun optionButtons() =
        listOf(btnQuizOption1, btnQuizOption2, btnQuizOption3, btnQuizOption4)

    private fun styleOption(button: MaterialButton, colorRes: Int) {
        val color = getColor(colorRes)
        button.strokeColor = ColorStateList.valueOf(color)
        button.strokeWidth = 3
        button.backgroundTintList = ColorStateList.valueOf(color)
        button.setTextColor(getColor(android.R.color.white))
    }

    private fun styleOptionDefault(button: MaterialButton) {
        button.strokeColor = ColorStateList.valueOf(getColor(R.color.divider))
        button.strokeWidth = 1
        button.backgroundTintList = ColorStateList.valueOf(getColor(R.color.card_bg))
        button.setTextColor(getColor(R.color.text_primary))
    }

    private fun resetOptions() {
        optionButtons().forEach { styleOptionDefault(it) }
        selectedAnswer = 0
        answered = false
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