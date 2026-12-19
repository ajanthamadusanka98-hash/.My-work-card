package com.jollyaja.myworkcard

import android.os.Bundle
import android.graphics.Color
import android.net.Uri
import android.view.Gravity
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var root: LinearLayout
    private var selectedCard: Uri? = null
    private val prefs by lazy { getSharedPreferences("work_days", MODE_PRIVATE) }

    private val pickCard = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            selectedCard = uri
            showCardPreview(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun base(title: String) {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
            setBackgroundColor(Color.rgb(246, 248, 251))
        }
        root.addView(TextView(this).apply {
            text = title
            textSize = 25f
            setTextColor(Color.rgb(20, 48, 78))
            setPadding(0, 8, 0, 22)
        })
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun button(label: String, action: () -> Unit) {
        root.addView(Button(this).apply {
            text = label
            isAllCaps = false
            setOnClickListener { action() }
        })
    }

    private fun addText(value: String, size: Int = 15) {
        root.addView(TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(Color.DKGRAY)
            setPadding(0, 10, 0, 12)
        })
    }

    private fun showHome() {
        base("My Work Card")
        addText("වැඩ කළ දවස් සටහන් කරගන්න · Track your work days · ימי העבודה שלך")
        button("📷  Upload Card Photo") { pickCard.launch("image/*") }
        button("🗓  Work Calendar") { showWorkCalendar() }
        button("🇮🇱  Israel Holidays") { showHolidays() }
        button("🧾  Monthly Work Report") { showReport() }
        addText("Prototype 0.2 · Work-day marks are saved on this phone.", 12)
    }

    private fun showCardPreview(uri: Uri) {
        base("Your Original Card")
        root.addView(ImageView(this).apply {
            setImageURI(uri)
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
        })
        addText("ඔයාගේ මුල් කාඩ්පතේ ඡායාරූපය මෙහි පෙන්වයි. OCR සහ මුද්‍රිත ආකෘතියට සමාන හිස් editable card එකක් සෑදීම ඊළඟ සංවර්ධන අදියරයි.")
        button("Choose another photo") { pickCard.launch("image/*") }
        button("Back to Home") { showHome() }
    }

    private fun showWorkCalendar() {
        val now = Calendar.getInstance()
        val year = now.get(Calendar.YEAR)
        val month = now.get(Calendar.MONTH)
        val monthKey = String.format(Locale.US, "%04d-%02d", year, month + 1)
        base("Work Calendar")
        addText("${now.getDisplayName(Calendar.MONTH, Calendar.LONG, Locale.ENGLISH)} $year", 19)
        addText("දවසක් තෝරලා වැඩ කළ දිනයක් ලෙස සලකුණු කරන්න. නැවත තට්ටු කළොත් ඉවත් වේ.", 13)
        val grid = GridLayout(this).apply { columnCount = 7 }
        listOf("Sun","Mon","Tue","Wed","Thu","Fri","Sat").forEach { grid.addView(dayCell(it, true, null)) }
        val first = Calendar.getInstance().apply { set(year, month, 1) }
        repeat(first.get(Calendar.DAY_OF_WEEK) - 1) { grid.addView(dayCell("", false, null)) }
        val count = first.getActualMaximum(Calendar.DAY_OF_MONTH)
        for (day in 1..count) grid.addView(dayCell(day.toString(), false) {
            val key = "$monthKey-$day"
            val marked = prefs.getBoolean(key, false)
            prefs.edit().putBoolean(key, !marked).apply()
            showWorkCalendar()
        }.apply {
            val key = "$monthKey-$day"
            val marked = prefs.getBoolean(key, false)
            setBackgroundColor(if (marked) Color.rgb(44, 150, 105) else Color.WHITE)
            setTextColor(if (marked) Color.WHITE else Color.rgb(35, 55, 75))
            text = if (marked) "✓\n$day" else day.toString()
        })
        root.addView(grid)
        val total = (1..count).count { prefs.getBoolean("$monthKey-$it", false) }
        addText("Marked work days this month: $total", 17)
        button("Back") { showHome() }
    }

    private fun dayCell(label: String, header: Boolean, action: (() -> Unit)?): TextView =
        TextView(this).apply {
            text = label
            gravity = Gravity.CENTER
            textSize = if (header) 11f else 14f
            setTextColor(if (header) Color.WHITE else Color.rgb(35, 55, 75))
            setBackgroundColor(if (header) Color.rgb(23, 54, 93) else Color.WHITE)
            val p = (resources.displayMetrics.density * 5).toInt()
            setPadding(p, p * 2, p, p * 2)
            val lp = GridLayout.LayoutParams().apply {
                width = 0
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(2, 2, 2, 2)
            }
            layoutParams = lp
            if (action != null) setOnClickListener { action() }
        }

    private fun showHolidays() {
        base("Israel Holidays 🇮🇱")
        addText("නිවාඩු දිනයන් වසර අනුව වෙනස් වේ. නිවැරදි දින සහ නිවාඩු ආරම්භ/අවසන් වේලාවන් එක් කිරීමට විශ්වාසදායක වාර්ෂික දත්ත සම්බන්ධ කළ යුතුයි.")
        listOf("Rosh Hashanah", "Yom Kippur", "Sukkot", "Simchat Torah", "Hanukkah", "Tu Bishvat", "Purim", "Passover (Pesach)", "Yom HaAtzmaut", "Shavuot").forEach { addText("• $it", 16) }
        button("Back") { showHome() }
    }

    private fun showReport() {
        val now = Calendar.getInstance()
        val key = String.format(Locale.US, "%04d-%02d", now.get(Calendar.YEAR), now.get(Calendar.MONTH) + 1)
        val count = now.getActualMaximum(Calendar.DAY_OF_MONTH)
        val total = (1..count).count { prefs.getBoolean("$key-$it", false) }
        base("Monthly Work Report")
        addText("Marked work days: $total", 19)
        addText("Work hours and overtime: not entered yet", 15)
        addText("වැඩ කළ දින ගණන දැන් Calendar එකෙන් ස්වයංක්‍රීයව ගණනය වේ.")
        button("Back") { showHome() }
    }
}
