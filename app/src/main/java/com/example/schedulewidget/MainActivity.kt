package com.example.schedulewidget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val days = arrayOf("Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье")
    private var selectedDay = "Понедельник"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val prefs = getSharedPreferences("SchedulePrefs", Context.MODE_PRIVATE)
        val spinnerDay = findViewById<Spinner>(R.id.spinner_day)
        val inputTime = findViewById<EditText>(R.id.input_time)
        val inputSubject = findViewById<EditText>(R.id.input_subject)
        val btnAdd = findViewById<Button>(R.id.btn_add)
        val btnClear = findViewById<Button>(R.id.btn_clear)
        val switchTheme = findViewById<Switch>(R.id.switch_theme)
        val seekbarSize = findViewById<SeekBar>(R.id.seekbar_size)
        val textSizeLabel = findViewById<TextView>(R.id.text_size_label)
        val previewText = findViewById<TextView>(R.id.preview_text)

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, days)
        spinnerDay.adapter = adapter

        fun refreshUI() {
            val current = prefs.getString("lessons_$selectedDay", "") ?: ""
            previewText.text = if (current.isEmpty()) "Список уроков пуст" else current
            updateAllWidgets()
        }

        spinnerDay.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedDay = days[position]
                refreshUI()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        btnAdd.setOnClickListener {
            val time = inputTime.text.toString().trim()
            val subject = inputSubject.text.toString().trim()
            if (time.isNotEmpty() && subject.isNotEmpty()) {
                val old = prefs.getString("lessons_$selectedDay", "") ?: ""
                val updated = if (old.isEmpty()) "$time — $subject" else "$old\n$time — $subject"
                prefs.edit().putString("lessons_$selectedDay", updated).apply()
                inputTime.text.clear()
                inputSubject.text.clear()
                refreshUI()
            }
        }

        btnClear.setOnClickListener {
            prefs.edit().remove("lessons_$selectedDay").apply()
            refreshUI()
        }

        switchTheme.isChecked = prefs.getBoolean("isDark", false)
        switchTheme.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("isDark", isChecked).apply()
            updateAllWidgets()
        }

        val savedSize = prefs.getFloat("fontSize", 14f).toInt()
        seekbarSize.progress = savedSize - 10
        textSizeLabel.text = "Размер шрифта в виджете: $savedSize"

        seekbarSize.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val newSize = progress + 10
                textSizeLabel.text = "Размер шрифта в виджете: $newSize"
                prefs.edit().putFloat("fontSize", newSize.toFloat()).apply()
                updateAllWidgets()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        refreshUI()
    }

    private fun updateAllWidgets() {
        val manager = AppWidgetManager.getInstance(this)
        val ids = manager.getAppWidgetIds(ComponentName(this, ScheduleWidget::class.java))
        for (id in ids) {
            ScheduleWidget.updateAppWidget(this, manager, id)
        }
    }
}
