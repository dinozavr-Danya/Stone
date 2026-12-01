package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URL
import kotlin.math.abs

/**
 * Раздел «Камни»: назад, меню (3 точки → Обновить), название, фото,
 * описание и смена камня кнопками по бокам или свайпом.
 */
class StonesActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageButton
    private lateinit var btnMenu: ImageButton
    private lateinit var btnPrev: ImageButton
    private lateinit var btnNext: ImageButton
    private lateinit var ivStone: ImageView
    private lateinit var tvName: TextView
    private lateinit var tvDescription: TextView
    private lateinit var pbStones: ProgressBar
    private lateinit var btnQuiz: MaterialButton

    private val minerals = mutableListOf<Mineral>()
    private var currentIndex = 0

    private var touchStartX = 0f
    private var touchStartY = 0f
    private val swipeThreshold = 120

    private val mineralsCsvUrl =
        "https://docs.google.com/spreadsheets/d/1tdn3zSU5oCPmsNJECXW1B3Vy0nsXkopIS1lKzXKiioU/gviz/tq?tqx=out:csv&sheet=Лист1"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stones)

        initViews()
        setupClickListeners()
        loadMinerals()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnStonesBack)
        btnMenu = findViewById(R.id.btnStonesMenu)
        btnPrev = findViewById(R.id.btnStonePrev)
        btnNext = findViewById(R.id.btnStoneNext)
        ivStone = findViewById(R.id.ivStone)
        tvName = findViewById(R.id.tvStoneName)
        tvDescription = findViewById(R.id.tvStoneDescription)
        pbStones = findViewById(R.id.pbStones)
        btnQuiz = findViewById(R.id.btnStoneQuiz)
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener { finish() }
        btnPrev.setOnClickListener { showPrevious() }
        btnNext.setOnClickListener { showNext() }

        // Прямой переход к квизу — без вопроса об изучении выставки
        btnQuiz.setOnClickListener {
            startActivity(Intent(this, QuizLoadingActivity::class.java))
        }

        btnMenu.setOnClickListener { anchor ->
            val popup = PopupMenu(this, anchor)
            popup.menu.add("Обновить")
            popup.setOnMenuItemClickListener {
                loadMinerals()
                true
            }
            popup.show()
        }
    }

    /**
     * Свайп ловим на уровне активити — иначе касания съедают ScrollView с описанием
     * и фото, и листание камней не срабатывает.
     */
    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                touchStartX = ev.x
                touchStartY = ev.y
            }
            MotionEvent.ACTION_UP -> {
                val dx = ev.x - touchStartX
                val dy = ev.y - touchStartY
                if (abs(dx) > swipeThreshold && abs(dx) > abs(dy) * 1.5f) {
                    if (dx > 0) showPrevious() else showNext()
                }
            }
        }
        return super.dispatchTouchEvent(ev)
    }

    private fun loadMinerals() {
        pbStones.visibility = View.VISIBLE
        if (minerals.isEmpty()) tvName.text = "Загрузка..."

        lifecycleScope.launch {
            val csvFromNetwork = withContext(Dispatchers.IO) {
                try {
                    URL(mineralsCsvUrl).readText()
                } catch (e: Exception) {
                    e.printStackTrace()
                    null
                }
            }

            // Успешную выгрузку сохраняем, чтобы данные остались после выхода из приложения
            if (!csvFromNetwork.isNullOrBlank()) {
                DataCache.save(this@StonesActivity, DataCache.MINERALS_FILE, csvFromNetwork)
            }
            val csv = if (!csvFromNetwork.isNullOrBlank()) {
                csvFromNetwork
            } else {
                DataCache.load(this@StonesActivity, DataCache.MINERALS_FILE)
            }

            val loaded = csv?.let { parseMineralsFromCsv(it) } ?: emptyList()

            pbStones.visibility = View.GONE
            if (loaded.isEmpty()) {
                if (minerals.isEmpty()) {
                    tvName.text = "Нет данных"
                    tvDescription.text = "Проверьте подключение и нажмите «Обновить»."
                }
                Toast.makeText(this@StonesActivity, "Не удалось обновить данные", Toast.LENGTH_SHORT).show()
                return@launch
            }

            minerals.clear()
            minerals.addAll(loaded)
            currentIndex = 0
            showCurrent()
            val message = if (!csvFromNetwork.isNullOrBlank()) {
                "Загружено ${minerals.size} камней"
            } else {
                "Нет сети — показаны сохранённые данные"
            }
            Toast.makeText(this@StonesActivity, message, Toast.LENGTH_SHORT).show()
        }
    }

    private fun parseMineralsFromCsv(csv: String): List<Mineral> {
        val result = mutableListOf<Mineral>()
        val lines = csv.split("\n")
        if (lines.size <= 1) return result

        for (i in 1 until lines.size) {
            val line = lines[i].trim()
            if (line.isEmpty()) continue
            val columns = parseCsvLine(line)
            if (columns.size < 3) continue

            val name = columns[0].trim()
            val imageUrl = columns[1].trim()
            val description = columns.subList(2, columns.size).joinToString(", ").trim()
            if (name.isEmpty()) continue

            result.add(Mineral(i, name, imageUrl, description))
        }
        return result
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        for (char in line) {
            when {
                char == '"' -> inQuotes = !inQuotes
                char == ',' && !inQuotes -> {
                    result.add(current.toString())
                    current.clear()
                }
                else -> current.append(char)
            }
        }
        result.add(current.toString())
        return result
    }

    private fun showCurrent() {
        if (minerals.isEmpty()) return
        val mineral = minerals[currentIndex]

        tvName.text = mineral.name
        tvDescription.text = mineral.description

        Glide.with(this)
            .load(mineral.imageUrl)
            .placeholder(R.drawable.placeholder_image)
            .error(R.drawable.placeholder_image)
            .into(ivStone)
    }

    private fun showPrevious() {
        if (minerals.isEmpty()) return
        currentIndex = (currentIndex - 1 + minerals.size) % minerals.size
        showCurrent()
    }

    private fun showNext() {
        if (minerals.isEmpty()) return
        currentIndex = (currentIndex + 1) % minerals.size
        showCurrent()
    }
}
