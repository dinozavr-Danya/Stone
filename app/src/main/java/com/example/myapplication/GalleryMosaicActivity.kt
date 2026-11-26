package com.example.myapplication

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2

class GalleryMosaicActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager2
    private lateinit var tvPageIndicator: TextView
    private lateinit var btnBack: ImageView

    // Список изображений для студии мозаики
    private val imageResources = mutableListOf<Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gallery_mosaic)

        loadImages()
        initViews()
        setupViewPager()
        setupClickListeners()
    }

    private fun loadImages() {
        // Добавляем изображения для мозаики
        val possibleImages = listOf(
            R.drawable.mosaic_example_1,
            R.drawable.mosaic_example_2,
            R.drawable.mosaic_example_3,
            R.drawable.mosaic_example_4,
            R.drawable.mosaic_example_5
        )

        for (resId in possibleImages) {
            try {
                resources.getResourceName(resId)
                imageResources.add(resId)
            } catch (e: Exception) {
                println("Ресурс не найден: $resId")
            }
        }

        // Если нет ни одного изображения, добавляем заглушку
        if (imageResources.isEmpty()) {
            imageResources.add(R.drawable.placeholder_image)
        }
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
    }
}