package com.example.myapplication

import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import android.widget.VideoView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import kotlin.math.max

class MainActivity : AppCompatActivity() {

    private lateinit var root: FrameLayout
    private lateinit var videoBackground: VideoView
    private lateinit var videoFallback: ImageView
    private lateinit var btnSound: ImageButton
    private lateinit var swipeHint: LinearLayout
    private lateinit var menuPanel: LinearLayout
    private lateinit var menuLogo: ImageView

    private var mediaPlayer: MediaPlayer? = null
    private var videoReady = false
    private var soundOn = false

    private var menuOpen = false
    private var panelHiddenY = 0f

    private var touchStartY = 0f
    private val swipeThreshold = 120

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        applyResponsiveLogo()
        setupVideo()
        setupMenuPanel()
        setupClickListeners()
    }

    /**
     * Логотип на главном меню автоматически подстраивается под ширину экрана:
     * занимает ~55% ширины, поэтому на планшетах он заметно крупнее, чем на телефонах.
     */
    private fun applyResponsiveLogo() {
        val widthDp = (resources.configuration.screenWidthDp * 0.55f).toInt()
        val heightDp = (widthDp / 1.07f).toInt()
        val density = resources.displayMetrics.density
        val lp = menuLogo.layoutParams
        lp.width = (widthDp * density).toInt()
        lp.height = (heightDp * density).toInt()
        menuLogo.layoutParams = lp
    }

    private fun initViews() {
        root = findViewById(R.id.mainRoot)
        videoBackground = findViewById(R.id.videoBackground)
        videoFallback = findViewById(R.id.videoFallback)
        btnSound = findViewById(R.id.btnSound)
        swipeHint = findViewById(R.id.swipeHint)
        menuPanel = findViewById(R.id.menuPanel)
        menuLogo = findViewById(R.id.ivMenuLogo)
    }

    private fun setupVideo() {
        val resId = resources.getIdentifier("museum", "raw", packageName)
        if (resId == 0) {
            videoBackground.visibility = View.GONE
            videoFallback.visibility = View.VISIBLE
            return
        }

        videoFallback.visibility = View.GONE
        videoBackground.visibility = View.VISIBLE
        videoBackground.setVideoURI(Uri.parse("android.resource://$packageName/$resId"))
        videoBackground.setOnPreparedListener { mp ->
            mediaPlayer = mp
            videoReady = true
            mp.isLooping = true
            applySoundState()
            fitVideoToScreen(mp.videoWidth, mp.videoHeight)
            videoBackground.start()
        }
        videoBackground.setOnErrorListener { _, _, _ ->
            videoReady = false
            videoBackground.visibility = View.GONE
            videoFallback.visibility = View.VISIBLE
            true
        }
    }


    private fun fitVideoToScreen(videoW: Int, videoH: Int) {
        if (videoW <= 0 || videoH <= 0) return
        val viewW = root.width
        val viewH = root.height
        if (viewW <= 0 || viewH <= 0) {
            videoBackground.post { fitVideoToScreen(videoW, videoH) }
            return
        }
        val scale = max(viewW.toFloat() / videoW, viewH.toFloat() / videoH)
        val lp = videoBackground.layoutParams
        lp.width = (videoW * scale).toInt()
        lp.height = (videoH * scale).toInt()
        videoBackground.layoutParams = lp
    }

    private fun applySoundState() {
        val volume = if (soundOn) 1f else 0f
        mediaPlayer?.setVolume(volume, volume)
        btnSound.setImageResource(if (soundOn) R.drawable.ic_sound_on else R.drawable.ic_sound_off)
        btnSound.contentDescription = if (soundOn) "Выключить звук" else "Включить звук"
    }

    override fun onResume() {
        super.onResume()
        if (videoReady) videoBackground.start()
    }

    override fun onPause() {
        super.onPause()
        if (videoReady) videoBackground.pause()
    }

    private fun setupMenuPanel() {
        menuPanel.post {
            panelHiddenY = menuPanel.height.toFloat()
            menuPanel.translationY = panelHiddenY
            menuPanel.visibility = View.VISIBLE
        }
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> touchStartY = ev.y
            MotionEvent.ACTION_UP -> {
                val dy = ev.y - touchStartY
                if (dy < -swipeThreshold && !menuOpen) {
                    openMenu()
                } else if (dy > swipeThreshold && menuOpen) {
                    closeMenu()
                }
            }
        }
        return super.dispatchTouchEvent(ev)
    }

    private fun showSwipeHint() {
        swipeHint.animate().cancel()
        swipeHint.alpha = 1f
        swipeHint.visibility = View.VISIBLE
    }

    private fun openMenu() {
        if (menuOpen) return
        menuOpen = true
        swipeHint.animate().cancel()
        swipeHint.visibility = View.INVISIBLE
        menuPanel.visibility = View.VISIBLE
        menuPanel.animate().translationY(0f).setDuration(250).start()
    }

    private fun closeMenu() {
        if (!menuOpen) return
        menuOpen = false
        menuPanel.animate().translationY(panelHiddenY).setDuration(250).start()
        showSwipeHint()
    }

    override fun onBackPressed() {
        if (menuOpen) {
            closeMenu()
        } else {
            super.onBackPressed()
        }
    }


    private fun setupClickListeners() {
        btnSound.setOnClickListener {
            soundOn = !soundOn
            applySoundState()
        }
        swipeHint.setOnClickListener { openMenu() }

        findViewById<MaterialButton>(R.id.btnMenuStones).setOnClickListener {
            startActivity(Intent(this, StonesActivity::class.java))
        }

        findViewById<MaterialButton>(R.id.btnMenuQuiz).setOnClickListener {
            showQuizIntroDialog()
        }

        findViewById<MaterialButton>(R.id.btnMenuWorkshop).setOnClickListener {
            openSection(SectionActivity.SECTION_WORKSHOP)
        }

        findViewById<MaterialButton>(R.id.btnMenuMosaic).setOnClickListener {
            openSection(SectionActivity.SECTION_MOSAIC)
        }

        findViewById<MaterialButton>(R.id.btnMenuGeoTourism).setOnClickListener {
            openSection(SectionActivity.SECTION_GEO)
        }

        findViewById<MaterialButton>(R.id.btnMenuDevelopers).setOnClickListener {
            startActivity(Intent(this, DevelopersActivity::class.java))
        }
    }

    private fun openSection(section: String) {
        val intent = Intent(this, SectionActivity::class.java)
        intent.putExtra(SectionActivity.EXTRA_SECTION, section)
        startActivity(intent)
    }

    private fun showQuizIntroDialog() {
        AlertDialog.Builder(this)
            .setTitle("Вы читали информацию?")
            .setMessage("Перед прохождением квиза рекомендуем изучить раздел «Камни».")
            .setPositiveButton("Да") { _, _ ->
                startActivity(Intent(this, QuizLoadingActivity::class.java))
            }
            .setNegativeButton("Нет") { _, _ ->
                Toast.makeText(this, "Сначала изучите камни", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, StonesActivity::class.java))
            }
            .show()
    }
}
