package com.example.schedulewidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.util.TypedValue
import android.widget.RemoteViews
import java.util.Calendar

class ScheduleWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val prefs = context.getSharedPreferences("SchedulePrefs", Context.MODE_PRIVATE)
            
            // Определяем текущий день недели
            val calendar = Calendar.getInstance()
            val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
            val dayNames = mapOf(
                Calendar.MONDAY to "Понедельник",
                Calendar.TUESDAY to "Вторник",
                Calendar.WEDNESDAY to "Среда",
                Calendar.THURSDAY to "Четверг",
                Calendar.FRIDAY to "Пятница",
                Calendar.SATURDAY to "Суббота",
                Calendar.SUNDAY to "Воскресенье"
            )
            val todayName = dayNames[dayOfWeek] ?: "Понедельник"
            
            val schedule = prefs.getString("lessons_$todayName", "На сегодня уроков нет") ?: "На сегодня уроков нет"
            val isDark = prefs.getBoolean("isDark", false)
            val fontSize = prefs.getFloat("fontSize", 14f)

            val views = RemoteViews(context.packageName, R.layout.schedule_widget)
            views.setTextViewText(R.id.widget_title, todayName)
            views.setTextViewText(R.id.widget_content, schedule)
            
            // Применяем размер шрифта
            views.setTextViewTextSize(R.id.widget_content, TypedValue.COMPLEX_UNIT_SP, fontSize)
            views.setTextViewTextSize(R.id.widget_title, TypedValue.COMPLEX_UNIT_SP, fontSize + 2f)

            // Белая или черная тема
            if (isDark) {
                views.setInt(R.id.widget_container, "setBackgroundColor", Color.parseColor("#000000"))
                views.setTextColor(R.id.widget_title, Color.WHITE)
                views.setTextColor(R.id.widget_content, Color.parseColor("#E0E0E0"))
            } else {
                views.setInt(R.id.widget_container, "setBackgroundColor", Color.parseColor("#FFFFFF"))
                views.setTextColor(R.id.widget_title, Color.BLACK)
                views.setTextColor(R.id.widget_content, Color.parseColor("#222222"))
            }

            // Клик по виджету открывает настройки
            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
