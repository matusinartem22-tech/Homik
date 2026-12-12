package com.plates.numbers;

import android.appwidget.AppWidgetManager;

import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

import org.json.JSONObject;

@CapacitorPlugin(name = "ScheduleWidget")
public class ScheduleWidgetPlugin extends Plugin {
    @PluginMethod
    public void saveSchedule(PluginCall call) {
        String schedule = call.getString("schedule");
        if (schedule == null || schedule.trim().isEmpty()) {
            call.reject("Расписание не передано");
            return;
        }
        try {
            new JSONObject(schedule);
        } catch (Exception e) {
            call.reject("Некорректный формат расписания");
            return;
        }

        getContext().getSharedPreferences("schedule_widget", android.content.Context.MODE_PRIVATE)
            .edit()
            .putString("schedule_json", schedule)
            .apply();

        ScheduleWidget.refresh(getContext());
        call.resolve();
    }
}
