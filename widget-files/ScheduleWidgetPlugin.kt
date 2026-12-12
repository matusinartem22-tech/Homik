package com.plates.numbers

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin

@CapacitorPlugin(name = "ScheduleWidget")
class ScheduleWidgetPlugin : Plugin() {
    @PluginMethod
    fun saveSchedule(call: PluginCall) {
        val schedule = call.getString("schedule")
        if (schedule.isNullOrBlank()) {
            call.reject("Расписание не передано")
            return
        }

        context.getSharedPreferences("schedule_widget", Context.MODE_PRIVATE)
            .edit()
            .putString("schedule_json", schedule)
            .apply()

        val manager = AppWidgetManager.getInstance(context)
        val component = ComponentName(context, ScheduleWidget::class.java)
        val ids = manager.getAppWidgetIds(component)
        if (ids.isNotEmpty()) {
            val update = Intent(context, ScheduleWidget::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            }
            context.sendBroadcast(update)
        }
        call.resolve()
    }
}
