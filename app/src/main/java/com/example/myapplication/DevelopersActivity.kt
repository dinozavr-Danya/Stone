package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/**
 * Экран «Разработчики»: имя, фамилия и вклад каждого участника.
 */
class DevelopersActivity : AppCompatActivity() {

    private data class Developer(val name: String, val contribution: String)

    // Список команды: укажите вклад каждого участника
    private val developers = listOf(
        Developer("Максим Гайнанов", "Вклад: Руководитель проекта"),
        Developer("Данила Галлямов", "Вклад: Главный разработчик, капитан команды"),
        Developer("Кирилл Архипов", "Вклад: Дизайн приложения"),
        Developer("Эльвира Юсупова", "Вклад: Исправление багов, создание сайта")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_developers)

        findViewById<ImageButton>(R.id.btnDevelopersBack).setOnClickListener { finish() }

        val container = findViewById<LinearLayout>(R.id.developersContainer)
        val inflater = LayoutInflater.from(this)

        developers.forEach { dev ->
            val row = inflater.inflate(R.layout.item_developer, container, false)
            row.findViewById<TextView>(R.id.tvDevName).text = dev.name
            row.findViewById<TextView>(R.id.tvDevRole).text = dev.contribution
            container.addView(row)
        }
    }
}
