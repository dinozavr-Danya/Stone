package com.example.myapplication

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.URL
import javax.net.ssl.HttpsURLConnection

class MainActivity : AppCompatActivity() {

    // UI элементы
    private lateinit var btnStart: Button
    private lateinit var startScreen: LinearLayout
    private lateinit var mineralView: LinearLayout

    private lateinit var tvMineralName: TextView
    private lateinit var ivMineral: ImageView
    private lateinit var tvMineralDescription: TextView
    private lateinit var btnPrevious: ImageButton
    private lateinit var btnNext: ImageButton
    private lateinit var btnQuiz: MaterialButton
    private lateinit var btnBack: ImageView

    // Кнопки меню
    private lateinit var btnAbout: Button
    private lateinit var btnWorkshop: Button
    private lateinit var btnMosaic: Button
    private lateinit var btnGeoTourism: Button
    private lateinit var btnDevelopers: Button
    private lateinit var btnRefresh: Button



    // Данные
    private var minerals = mutableListOf<Mineral>()
    private var currentMineralIndex = 0

    // Для обработки свайпов
    private var touchStartX = 0f
    private val MIN_DISTANCE = 150

    private val googleSheetsCsvUrl = "https://docs.google.com/spreadsheets/d/1tdn3zSU5oCPmsNJECXW1B3Vy0nsXkopIS1lKzXKiioU/gviz/tq?tqx=out:csv&sheet=Лист1"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupClickListeners()
        setupSwipeListener()
        loadMineralsFromGoogleSheets()
    }

    private fun initViews() {
        btnStart = findViewById(R.id.btnStart)
        startScreen = findViewById(R.id.startScreen)
        mineralView = findViewById(R.id.mineralView)

        tvMineralName = findViewById(R.id.tvMineralName)
        ivMineral = findViewById(R.id.ivMineral)
        tvMineralDescription = findViewById(R.id.tvMineralDescription)
        btnPrevious = findViewById(R.id.btnPrevious)
        btnNext = findViewById(R.id.btnNext)
        btnQuiz = findViewById(R.id.btnQuiz)
        btnBack = findViewById(R.id.btnBack)

        btnAbout = findViewById(R.id.btnAbout)
        btnWorkshop = findViewById(R.id.btnWorkshop)
        btnMosaic = findViewById(R.id.btnMosaic)
        btnGeoTourism = findViewById(R.id.btnGeoTourism)
        btnDevelopers = findViewById(R.id.btnDevelopers)
        btnRefresh = findViewById(R.id.btnRefresh)


    }

    private fun setupClickListeners() {
        btnStart.setOnClickListener {
            startScreen.visibility = View.GONE
            mineralView.visibility = View.VISIBLE
            if (minerals.isEmpty()) {
                loadMineralsFromGoogleSheets()
            } else {
                showCurrentMineral()
            }
        }

        btnBack.setOnClickListener {
            mineralView.visibility = View.GONE
            startScreen.visibility = View.VISIBLE
        }

        btnPrevious.setOnClickListener { showPreviousMineral() }
        btnNext.setOnClickListener { showNextMineral() }

        btnQuiz.setOnClickListener {
            val intent = Intent(this, QuizLoadingActivity::class.java)
            startActivity(intent)
        }

        btnAbout.setOnClickListener { showAboutDialog() }
        btnWorkshop.setOnClickListener { showWorkshopDialog() }
        btnMosaic.setOnClickListener { showMosaicStudioDialog() }
        btnGeoTourism.setOnClickListener { showGeoTourismDialog() }
        btnDevelopers.setOnClickListener { showDevelopersDialog() }
        btnRefresh.setOnClickListener {
            loadMineralsFromGoogleSheets()
            Toast.makeText(this, "Данные обновлены", Toast.LENGTH_SHORT).show()
        }


    }

    override fun onBackPressed() {
        // Если виден экран просмотра камней - возвращаемся на стартовый экран
        if (mineralView.visibility == View.VISIBLE) {
            mineralView.visibility = View.GONE
            startScreen.visibility = View.VISIBLE
        } else {
            // Если на стартовом экране - закрываем приложение
            super.onBackPressed()
        }
    }
    private fun setupSwipeListener() {
        mineralView.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    touchStartX = event.x
                    true
                }
                MotionEvent.ACTION_UP -> {
                    val diffX = event.x - touchStartX
                    if (Math.abs(diffX) > MIN_DISTANCE) {
                        if (diffX > 0) {
                            showPreviousMineral()
                        } else {
                            showNextMineral()
                        }
                    }
                    true
                }
                else -> false
            }
        }
    }

    private fun showCurrentMineral() {
        if (minerals.isEmpty()) {
            tvMineralName.text = "Нет данных"
            tvMineralDescription.text = "Загрузите данные через кнопку Обновить"
            return
        }

        val mineral = minerals[currentMineralIndex]

        tvMineralName.text = mineral.name
        tvMineralDescription.text = mineral.description

        Glide.with(this)
            .load(mineral.imageLink)
            .placeholder(R.drawable.placeholder_image)
            .error(R.drawable.placeholder_image)
            .into(ivMineral)
    }

    private fun showPreviousMineral() {
        if (minerals.isEmpty()) return
        currentMineralIndex = (currentMineralIndex - 1 + minerals.size) % minerals.size
        showCurrentMineral()
    }

    private fun showNextMineral() {
        if (minerals.isEmpty()) return
        currentMineralIndex = (currentMineralIndex + 1) % minerals.size
        showCurrentMineral()
    }

    private fun loadMineralsFromGoogleSheets() {
        Thread {
            try {
                val url = URL(googleSheetsCsvUrl)
                val conn = url.openConnection() as HttpsURLConnection
                conn.requestMethod = "GET"
                conn.connect()

                if (conn.responseCode == 200) {
                    val reader = BufferedReader(InputStreamReader(conn.inputStream))
                    val lines = reader.readLines()
                    reader.close()

                    val newMinerals = mutableListOf<Mineral>()

                    for (line in lines.drop(1)) {
                        val trimmedLine = line.trim()
                        if (trimmedLine.isEmpty()) continue

                        val parts = trimmedLine.split(",").map { it.trim().removeSurrounding("\"") }

                        if (parts.size < 3) continue

                        val name = parts[0]
                        val imageLink = parts[1]
                        val description = parts.subList(2, parts.size).joinToString(", ")

                        newMinerals.add(Mineral(name, description, imageLink))
                    }

                    runOnUiThread {
                        if (newMinerals.isEmpty()) {
                            Toast.makeText(this, "Нет данных. Проверьте таблицу.", Toast.LENGTH_LONG).show()
                        } else {
                            minerals.clear()
                            minerals.addAll(newMinerals)
                            currentMineralIndex = 0
                            Toast.makeText(this, "Загружено ${minerals.size} минералов", Toast.LENGTH_SHORT).show()
                            if (mineralView.visibility == View.VISIBLE) {
                                showCurrentMineral()
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                runOnUiThread {
                    Toast.makeText(this, "Ошибка: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }.start()
    }

    private fun showAboutDialog() {
        alert("Музей Камня") {
            message = "Музей камня в Сатке — это место, где собрана уникальная коллекция минералов и горных пород Урала. Посетители могут не только увидеть редкие образцы, но и принять участие в мастер-классах, экскурсиях и геологических маршрутах."
            address = "Адрес: г. Сатка, ул. Пролетарская, д. 6"
            phone = "+7 908 047-37-76 (Денис Ахмадуллин)"
            email = "Группа ВК: mineralsatka"
            positiveButton("Позвонить") {
                dial("+79080473776")
            }
            neutralButton("Группа ВК") {
                openUrl("https://vk.com/mineralsatka")
            }
            negativeButton("Закрыть")
        }
    }

    private fun showWorkshopDialog() {
        alert("Камнерезная мастерская") {
            message = "В камнерезной мастерской проходят уникальные занятия, где можно не только увидеть, но и попробовать себя в обработке камня. Под руководством опытных наставников вы сможете создать собственное украшение или сувенир из натурального камня."
            address = "Адрес: г. Сатка, ул. Пролетарская, д. 6 (в здании Музея Камня)"
            phone = "+7 908 047-37-76 (Денис Ахмадуллин)"
            email = "Группа ВК: mineralsatka"
            positiveButton("Посмотреть примеры") {
                val intent = Intent(this@MainActivity, GalleryMosaicActivity::class.java)
                startActivity(intent)
            }
            neutralButton("Позвонить") {
                dial("+79080473776")
            }
            negativeButton("Закрыть")
        }
    }

    private fun showMosaicStudioDialog() {
        alert("Студия Мозаики") {
            message = "Проект «Студия мозаики» — это место, где из маленьких кусочков стекла, камня или керамики создаются картины и портреты. Идеальной территорией для реализации проекта является Саткинский муниципальный округ Челябинской области, где гармонично сочетаются современный стрит-арт, новая скульптура и богатая история, связанная с промышленностью. В недрах района сосредоточены месторождения различных полезных ископаемых: магнезит, доломит, офиокальцит, боксит, гранит, сидерит, железные руды, диабаз, мрамор, известняк. Наличие собственных материальных ресурсов, имеющие различную цветовую гамму, делает проект более познавательным, ознакомление детей с историей, наследием и культурой их малой Родины. Уникальность проекта, заключаться в том, что дети в качестве материала используют только камни местного происхождения, что станет еще и развитием локальной идентичности территории. Идея нашей студии - возрождение старинного ремесла мозаики, являющегося неотъемлемым культурным кодом России и его популяризация через современные сюжеты."
            address = "Адрес: г. Сатка, ул. Пролетарская, д. 6 (в здании Музея Камня)"
            phone = "+7 908 047-37-76 (Денис Ахмадуллин)"
            email = "Группа ВК: mineralsatka"
            positiveButton("Посмотреть примеры") {
                val intent = Intent(this@MainActivity, GalleryMosaicActivity::class.java)
                startActivity(intent)
            }
            neutralButton("Позвонить") {
                dial("+79080473776")
            }
            negativeButton("Закрыть")
        }
    }

    private fun showGeoTourismDialog() {
        alert("ГеоТуризм") {
            message = "На сегодняшний день установлено, что здоровье зависит от ряда внутренних и внешних факторов, а не только от физической формы человека. Это и нервно-эмоциональная нагрузка, стрессы, экологическая обстановка, питание, образ жизни, положение в обществе и многое другое. Возникает необходимость организации такого отдыха, который был «лечил» как тело, так и дух. Именно эти задачи призван обеспечивать туризм. Основная идея проекта «ГеоТуризм» заключается в проведении серии выездных туристско-краеведческих экскурсий по территории родного края, совместно c посещением музейных пространств, творческих мастерских, и создание изделий ручной работы.\n" +
                    "Выездные экскурсии, будут включать локации индустриального, историко-культурного и природного наследия: национальный природный парк «Зюраткуль», заводской комплекс «Пороги», природный комплекс «Айская долина» и Сикияз-Тамакский пещерный комплекс, предприятия «Магнезит» и «Бакальские рудники». Мероприятия проекта планируется проводить на базе существующего Музея Камня, в котором представлены образцы горных пород и минералов, а так же функционируют выставка Магия Магния, творческая студия мозаики и камнерезная мастерская.\n" +
                    "В «Камнерезной мастерской» и «Студии Мозаики», школьники сделают уникальные и локальные для данной территории изделия ручной работы из местного камня: медальон, брошь, значок, подставку, мозаику. Сделанные сувениры школьники смогут забрать с собой на память. Учебные занятия в Музее и в мастерских в системе с выездными экскурсиями, станут хорошим подспорьем в направлении образовательного туризма и уникальности проекта. Инновационная сторона \"ГеоТуризма\" заключается в том, что он направлен на познание путешествующими особенностей той или иной территории, в данном случае мы имеем виду наш родной Саткинский округ.\n" +
                    "\"ГеоТуризм\" для школьников даст следующие преимущества: - расширяет кругозор и повышает образовательный уровень; - развитие социальных навыков, самостоятельности и ответственности; - патриотическое воспитание."
            address = "Точки сбора: определяются перед каждым выездом"
            phone = "+7 908 047-37-76 (Денис Ахмадуллин)"
            email = "Группа ВК: mineralsatka"
            positiveButton("Позвонить") {
                dial("+79080473776")
            }
            neutralButton("Группа ВК") {
                openUrl("https://vk.com/mineralsatka")
            }
            negativeButton("Закрыть")
        }
    }

    private fun showDevelopersDialog() {
        alert("Разработчики") {
            message = "Приложение разработано в рамках проекта по популяризации геологии и камнерезного искусства.\n\nКоманда:\n- Данила Галлямов\n- Максим Гайнанов\nАрхипов Кирилл\n Бесмертных Евгений"
            positiveButton("Закрыть")
        }
    }

    private fun alert(title: String, block: AlertDialogBuilder.() -> Unit) {
        AlertDialogBuilder(this).apply {
            this.title = title
            block()
            create().show()
        }
    }

    private fun dial(number: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
        startActivity(intent)
    }

    private fun openUrl(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        startActivity(intent)
    }

    data class Mineral(
        val name: String,
        val description: String,
        val imageLink: String
    ) : java.io.Serializable

    // AlertDialog Builder
    class AlertDialogBuilder(val activity: AppCompatActivity) {
        var title = ""
        var message = ""
        var address = ""
        var phone = ""
        var email = ""

        private val dialog = AlertDialog.Builder(activity)
        private val view = activity.layoutInflater.inflate(R.layout.dialog_info, null)

        init {
            dialog.setView(view)
            dialog.setCancelable(true)
        }

        fun positiveButton(text: String, onClick: () -> Unit = {}) {
            dialog.setPositiveButton(text) { _, _ -> onClick() }
        }

        fun neutralButton(text: String, onClick: () -> Unit) {
            dialog.setNeutralButton(text) { _, _ -> onClick() }
        }

        fun negativeButton(text: String, onClick: () -> Unit = {}) {
            dialog.setNegativeButton(text) { _, _ -> onClick() }
        }

        fun create(): AlertDialog {
            val tvTitle = view.findViewById<TextView>(R.id.tvDialogTitle)
            val tvMessage = view.findViewById<TextView>(R.id.tvDialogMessage)
            val tvAddress = view.findViewById<TextView>(R.id.tvDialogAddress)
            val tvPhone = view.findViewById<TextView>(R.id.tvDialogPhone)
            val tvEmail = view.findViewById<TextView>(R.id.tvDialogEmail)
            val btnReadMore = view.findViewById<Button>(R.id.btnReadMore)

            tvTitle.text = title
            tvMessage.text = message
            tvAddress.text = address
            tvPhone.text = phone
            tvEmail.text = email

            if (address.isEmpty()) tvAddress.visibility = View.GONE
            if (phone.isEmpty()) tvPhone.visibility = View.GONE
            if (email.isEmpty()) tvEmail.visibility = View.GONE


            tvMessage.post {
                val lineCount = tvMessage.lineCount

                if (lineCount > 4 && title != "Разработчики" && title != "Музей Камня") {
                    btnReadMore.visibility = View.VISIBLE
                    tvMessage.maxLines = 4
                    tvMessage.ellipsize = android.text.TextUtils.TruncateAt.END

                    btnReadMore.setOnClickListener {
                        if (tvMessage.maxLines == 4) {
                            tvMessage.maxLines = Integer.MAX_VALUE
                            btnReadMore.text = "Свернуть"
                        } else {
                            tvMessage.maxLines = 4
                            btnReadMore.text = "Читать далее"
                        }
                    }
                } else {
                    btnReadMore.visibility = View.GONE
                    // Для коротких текстов показываем все строки
                    tvMessage.maxLines = Integer.MAX_VALUE
                }
            }

            dialog.setView(view)
            return dialog.create()
        }
    }
}