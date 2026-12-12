package com.plates.numbers

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import org.json.JSONObject
import java.util.Calendar

class ScheduleWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { updateWidget(context, manager, it) }
    }

    companion object {
        private fun updateWidget(context: Context, manager: AppWidgetManager, id: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_schedule)
            val calendar = Calendar.getInstance()
            val dayKey = calendar.get(Calendar.DAY_OF_WEEK).toString()
            val now = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
            val raw = context.getSharedPreferences("schedule_widget", Context.MODE_PRIVATE)
                .getString("schedule_json", "{}") ?: "{}"

            var status = "Расписание не заполнено"
            var detail = "Откройте приложение и укажите предметы"
            try {
                val lessons = JSONObject(raw).optJSONArray(dayKey)
                if (lessons == null || lessons.length() == 0) {
                    status = if (calendar.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY ||
                        calendar.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) "Выходной" else "Уроков нет"
                    detail = "Хорошего дня!"
                } else {
                    var found = false
                    for (i in 0 until lessons.length()) {
                        val lesson = lessons.getJSONObject(i)
                        val startText = lesson.optString("start", "00:00")
                        val endText = lesson.optString("end", "00:00")
                        val startParts = startText.split(":")
                        val endParts = endText.split(":")
                        if (startParts.size != 2 || endParts.size != 2) continue
                        val start = startParts[0].toInt() * 60 + startParts[1].toInt()
                        val end = endParts[0].toInt() * 60 + endParts[1].toInt()
                        val name = lesson.optString("name", lesson.optString("label", "Урок"))
                        if (now in start until end) {
                            status = "Сейчас: $name"
                            detail = "До конца: ${end - now} мин."
                            found = true
                            break
                        }
                        if (now < start) {
                            status = "Далее: $name"
                            detail = "Начало в $startText · через ${start - now} мин."
                            found = true
                            break
                        }
                    }
                    if (!found) {
                        status = "Уроки закончились"
                        detail = "Отдыхайте!"
                    }
                }
            } catch (_: Exception) {
                status = "Откройте приложение"
                detail = "Обновите расписание"
            }

            views.setTextViewText(R.id.widget_status, status)
            views.setTextViewText(R.id.widget_time, detail)
            val intent = Intent(context, MainActivity::class.java)
            val pending = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_status, pending)
            views.setOnClickPendingIntent(R.id.widget_time, pending)
            manager.updateAppWidget(id, views)
        }
    }
}
