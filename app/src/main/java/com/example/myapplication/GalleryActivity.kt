package com.example.myapplication

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide

class GalleryActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager2
    private lateinit var tvPageIndicator: TextView
    private lateinit var btnBack: ImageView

    private val imageResources = listOf(
        R.drawable.workshop_example_1,
        R.drawable.workshop_example_2,
        R.drawable.workshop_example_3,
        R.drawable.workshop_example_4,
        R.drawable.workshop_example_5
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gallery)

        initViews()
        setupViewPager()
        setupClickListeners()
    }

    private fun initViews() {
        viewPager = findViewById(R.id.viewPager)
        tvPageIndicator = findViewById(R.id.tvPageIndicator)
        btnBack = findViewById(R.id.btnBack)
    }

    private fun setupViewPager() {
        val adapter = ImagePagerAdapter(imageResources)
        viewPager.adapter = adapter

        tvPageIndicator.text = "1 / ${imageResources.size}"

        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                tvPageIndicator.text = "${position + 1} / ${imageResources.size}"
            }
        })
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener {
            finish()
        }

        // Дополнительно: можно закрыть по свайпу вниз
        // Для этого нужно добавить жест в PhotoView
    }
}