package com.plates.numbers 

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.util.Calendar

class ScheduleWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        private fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_schedule)

            val calendar = Calendar.getInstance()
            val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
            val currentTimeInMinutes = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)

            var statusText = "Уроки закончились"
            var timeText = "Отдыхайте 🎉"

            val isMonThu = (dayOfWeek == Calendar.MONDAY || dayOfWeek == Calendar.THURSDAY)
            val isTueWedFri = (dayOfWeek == Calendar.TUESDAY || dayOfWeek == Calendar.WEDNESDAY || dayOfWeek == Calendar.FRIDAY)

            if (isMonThu || isTueWedFri) {
                val lessons = if (isMonThu) {
                    listOf(
                        intArrayOf(11*60+35, 12*60+05, 0), intArrayOf(12*60+15, 12*60+45, 1),
                        intArrayOf(12*60+55, 13*60+25, 2), intArrayOf(13*60+35, 14*60+05, 3),
                        intArrayOf(14*60+15, 14*60+45, 99), intArrayOf(14*60+55, 15*60+25, 4),
                        intArrayOf(15*60+35, 16*60+05, 5), intArrayOf(16*60+15, 16*60+45, 6)
                    )
                } else {
                    listOf(
                        intArrayOf(10*60+55, 11*60+25, 0), intArrayOf(11*60+35, 12*60+05, 1),
                        intArrayOf(12*60+15, 12*60+45, 2), intArrayOf(12*60+55, 13*60+25, 3),
                        intArrayOf(13*60+35, 14*60+05, 4), intArrayOf(14*60+15, 14*60+45, 5),
                        intArrayOf(14*60+55, 15*60+25, 6)
                    )
                }

                for (lesson in lessons) {
                    val start = lesson[0]
                    val end = lesson[1]
                    val num = lesson[2]
                    val lessonName = if (num == 99) "Классный час" else "$num урок"

                    if (currentTimeInMinutes in start until end) {
                        statusText = "Сейчас: $lessonName"
                        timeText = "До звонка: ${end - currentTimeInMinutes} мин"
                        break
                    } else if (currentTimeInMinutes in (start - 10) until start) {
                        statusText = "Перемена"
                        timeText = "До урока: ${start - currentTimeInMinutes} мин"
                        break
                    }
                }
            } else {
                statusText = "Выходной"
                timeText = "Хороших выходных!"
            }

            views.setTextViewText(R.id.widget_status, statusText)
            views.setTextViewText(R.id.widget_time, timeText)

            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.widget_status, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
