package com.mindmaze.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import android.graphics.Typeface

class MainActivity : Activity() {
    private val gold = Color.rgb(220, 177, 91)
    private val cream = Color.rgb(238, 229, 208)
    private val bg = Color.rgb(8, 9, 14)
    private val questions = listOf(
        Q("ما العنصر الكيميائي الذي يرمز له بالرمز Au؟", listOf("الفضة","الذهب","النحاس","الألمنيوم"),1,"Au اختصار للاسم اللاتيني Aurum."),
        Q("كم عدد أضلاع الشكل السداسي؟", listOf("خمسة","ستة","سبعة","ثمانية"),1,"الشكل السداسي له ستة أضلاع."),
        Q("ما الكوكب المعروف بالكوكب الأحمر؟", listOf("الزهرة","المشتري","المريخ","عطارد"),2,"يظهر المريخ بلون مائل إلى الأحمر بسبب أكاسيد الحديد."),
        Q("ما عاصمة اليابان؟", listOf("كيوتو","طوكيو","أوساكا","ناغويا"),1,"طوكيو هي عاصمة اليابان."),
        Q("ما أكبر محيط على الأرض؟", listOf("الأطلسي","الهندي","المتجمد الشمالي","الهادئ"),3,"المحيط الهادئ هو الأكبر مساحة.")
    )
    private var index = 0
    private var score = 0
    private var seconds = 20
    private var timer: android.os.CountDownTimer? = null
    private lateinit var root: LinearLayout
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun baseLayout(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 32, 28, 28)
            setBackgroundColor(bg)
        }
    }

    private fun text(value: String, size: Float, color: Int = cream): TextView =
        TextView(this).apply {
            text = value; textSize = size; setTextColor(color)
            gravity = Gravity.CENTER; typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            setPadding(8, 12, 8, 12)
        }

    private fun button(value: String, action: () -> Unit): Button =
        Button(this).apply {
            text = value; setTextColor(Color.BLACK); setBackgroundColor(gold)
            textSize = 16f; setOnClickListener { action() }
        }

    private fun showHome() {
        root = baseLayout()
        root.addView(text("MIND MAZE", 34f, gold))
        root.addView(text("متاهة العقول", 27f))
        root.addView(text("كل إجابة تفتح باباً… وكل باب يقود إلى لغز جديد.", 16f))
        root.addView(text("اختر زمن التحدي", 18f, gold))
        val times = listOf(10,20,30,40,50)
        val row = LinearLayout(this).apply { gravity = Gravity.CENTER }
        times.forEach { t -> row.addView(Button(this).apply {
            text = "$t"; setTextColor(gold); setBackgroundColor(Color.rgb(35,30,23))
            setOnClickListener { seconds = t; startGame() }
        }) }
        root.addView(row)
        root.addView(button("ابدأ المتاهة", ::startGame))
        root.addView(text("نسخة تجريبية أولية — بنك أسئلة محلي", 12f, Color.GRAY))
        setContentView(root)
    }

    private fun startGame() {
        index = 0; score = 0
        showQuestion()
    }

    private fun showQuestion() {
        timer?.cancel()
        if (index >= questions.size) { showResult(); return }
        val q = questions[index]
        root = baseLayout()
        root.addView(text("البوابة ${index + 1} / ${questions.size}", 16f, gold))
        status = text("الوقت: $seconds ثانية", 17f, gold)
        root.addView(status)
        root.addView(text(q.prompt, 23f))
        q.answers.forEachIndexed { i, answer ->
            root.addView(button(answer) { choose(i, q) })
        }
        root.addView(text("النقاط: $score", 14f))
        setContentView(root)
        timer = object : android.os.CountDownTimer(seconds * 1000L, 1000L) {
            override fun onTick(millis: Long) { status.text = "الوقت: ${millis / 1000} ثانية" }
            override fun onFinish() { index++; showQuestion() }
        }.start()
    }

    private fun choose(choice: Int, q: Q) {
        timer?.cancel()
        if (choice == q.correct) score += 100
        AlertDialogBuilder.show(this, if (choice == q.correct) "إجابة صحيحة" else "إجابة غير صحيحة",
            q.explanation) { index++; showQuestion() }
    }

    private fun showResult() {
        root = baseLayout()
        root.addView(text("انتهت الرحلة", 30f, gold))
        root.addView(text("نتيجتك: $score", 25f))
        root.addView(button("أعد المحاولة", ::showHome))
        setContentView(root)
    }

    data class Q(val prompt: String, val answers: List<String>, val correct: Int, val explanation: String)
}

private object AlertDialogBuilder {
    fun show(activity: Activity, title: String, message: String, next: () -> Unit) {
        android.app.AlertDialog.Builder(activity).setTitle(title).setMessage(message)
            .setCancelable(false).setPositiveButton("متابعة") { _, _ -> next() }.show()
    }
}
