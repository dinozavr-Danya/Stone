package com.example.myapplication

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2

/**
 * Универсальный экран раздела: камнерезная мастерская / студия мозаики / геотуризм.
 * Фото (листаются и приближаются), описание и кнопка «Записаться».
 */
class SectionActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageButton
    private lateinit var tvBarTitle: TextView
    private lateinit var pager: ViewPager2
    private lateinit var tvIndicator: TextView
    private lateinit var tvTitle: TextView
    private lateinit var tvDescription: TextView

    private val phone = "+79080473776"
    private val vkUrl = "https://vk.com/mineralsatka"

    private data class SectionContent(
        val title: String,
        val description: String,
        val images: List<Int>
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_section)

        val content = contentFor(intent.getStringExtra(EXTRA_SECTION))

        initViews()
        bind(content)
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnSectionBack)
        tvBarTitle = findViewById(R.id.tvSectionBarTitle)
        pager = findViewById(R.id.sectionPager)
        tvIndicator = findViewById(R.id.tvSectionIndicator)
        tvTitle = findViewById(R.id.tvSectionTitle)
        tvDescription = findViewById(R.id.tvSectionDescription)

        btnBack.setOnClickListener { finish() }
        findViewById<android.view.View>(R.id.btnSignup).setOnClickListener { showSignupDialog() }
    }

    private fun bind(content: SectionContent) {
        tvBarTitle.text = content.title
        tvTitle.text = content.title
        tvDescription.text = content.description

        pager.adapter = ImagePagerAdapter(content.images)
        tvIndicator.text = "1 / ${content.images.size}"
        pager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                tvIndicator.text = "${position + 1} / ${content.images.size}"
            }
        })
    }

    private fun showSignupDialog() {
        AlertDialog.Builder(this)
            .setTitle("Записаться")
            .setMessage("Позвоните нам или напишите в группу ВК, чтобы записаться.")
            .setPositiveButton("Позвонить") { _, _ -> dial(phone) }
            .setNeutralButton("Группа ВК") { _, _ -> openUrl(vkUrl) }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun dial(number: String) {
        startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")))
    }

    private fun openUrl(url: String) {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }

    private fun contentFor(section: String?): SectionContent = when (section) {
        SECTION_MOSAIC -> SectionContent(
            title = "Студия мозаики",
            description = "Проект «Студия мозаики» — это место, где из маленьких кусочков стекла, камня или керамики создаются картины и портреты. Идеальной территорией для реализации проекта является Саткинский муниципальный округ Челябинской области, где гармонично сочетаются современный стрит-арт, новая скульптура и богатая история, связанная с промышленностью. В недрах района сосредоточены месторождения различных полезных ископаемых: магнезит, доломит, офиокальцит, боксит, гранит, сидерит, железные руды, диабаз, мрамор, известняк. Наличие собственных материальных ресурсов, имеющих различную цветовую гамму, делает проект более познавательным, знакомит детей с историей, наследием и культурой их малой Родины. Уникальность проекта заключается в том, что дети в качестве материала используют только камни местного происхождения, что станет ещё и развитием локальной идентичности территории. Идея нашей студии — возрождение старинного ремесла мозаики, являющегося неотъемлемым культурным кодом России, и его популяризация через современные сюжеты.",
            images = listOf(
                R.drawable.mosaic_example_1,
                R.drawable.mosaic_example_2,
                R.drawable.mosaic_example_3,
                R.drawable.mosaic_example_4,
                R.drawable.mosaic_example_5
            )
        )

        SECTION_GEO -> SectionContent(
            title = "ГеоТуризм",
            description = "На сегодняшний день установлено, что здоровье зависит от ряда внутренних и внешних факторов, а не только от физической формы человека. Это и нервно-эмоциональная нагрузка, стрессы, экологическая обстановка, питание, образ жизни, положение в обществе и многое другое. Возникает необходимость организации такого отдыха, который «лечил» бы как тело, так и дух. Именно эти задачи призван обеспечивать туризм.\n\n" +
                "Основная идея проекта «ГеоТуризм» заключается в проведении серии выездных туристско-краеведческих экскурсий по территории родного края совместно с посещением музейных пространств, творческих мастерских и созданием изделий ручной работы. Выездные экскурсии будут включать локации индустриального, историко-культурного и природного наследия: национальный природный парк «Зюраткуль», заводской комплекс «Пороги», природный комплекс «Айская долина» и Сикияз-Тамакский пещерный комплекс, предприятия «Магнезит» и «Бакальские рудники».\n\n" +
                "Мероприятия проекта планируется проводить на базе существующего Музея Камня, в котором представлены образцы горных пород и минералов, а также функционируют выставка «Магия Магния», творческая студия мозаики и камнерезная мастерская. В «Камнерезной мастерской» и «Студии Мозаики» школьники сделают уникальные изделия ручной работы из местного камня: медальон, брошь, значок, подставку, мозаику. Сделанные сувениры школьники смогут забрать с собой на память.\n\n" +
                "«ГеоТуризм» для школьников даст следующие преимущества: расширяет кругозор и повышает образовательный уровень; развитие социальных навыков, самостоятельности и ответственности; патриотическое воспитание.",
            images = listOf(
                R.drawable.geo_1,
                R.drawable.geo_2,
                R.drawable.geo_3,
                R.drawable.geo_4,
                R.drawable.geo_5


            )
        )

        else -> SectionContent(
            title = "Камнерезная мастерская",
            description = "В камнерезной мастерской проходят уникальные занятия, где можно не только увидеть, но и попробовать себя в обработке камня. Под руководством опытных наставников вы сможете создать собственное украшение или сувенир из натурального камня.",
            images = listOf(
                R.drawable.workshop_example_1,
                R.drawable.workshop_example_2,
                R.drawable.workshop_example_3,
                R.drawable.workshop_example_4,
                R.drawable.workshop_example_5
            )
        )
    }

    companion object {
        const val EXTRA_SECTION = "section"
        const val SECTION_WORKSHOP = "workshop"
        const val SECTION_MOSAIC = "mosaic"
        const val SECTION_GEO = "geo"
    }
}
