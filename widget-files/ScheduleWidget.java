package com.plates.numbers;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Calendar;

public class ScheduleWidget extends AppWidgetProvider {
    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) updateWidget(context, manager, id);
    }

    public static void refresh(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new android.content.ComponentName(context, ScheduleWidget.class));
        if (ids.length > 0) {
            Intent intent = new Intent(context, ScheduleWidget.class);
            intent.setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
            intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids);
            context.sendBroadcast(intent);
        }
    }

    private static void updateWidget(Context context, AppWidgetManager manager, int id) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_schedule);
        Calendar calendar = Calendar.getInstance();
        int dayKey = calendar.get(Calendar.DAY_OF_WEEK);
        int now = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE);
        String raw = context.getSharedPreferences("schedule_widget", Context.MODE_PRIVATE)
            .getString("schedule_json", "{}");

        String status = "Расписание не заполнено";
        String detail = "Откройте приложение и укажите предметы";

        try {
            JSONArray lessons = new JSONObject(raw).optJSONArray(String.valueOf(dayKey));
            if (lessons == null || lessons.length() == 0) {
                status = (dayKey == Calendar.SATURDAY || dayKey == Calendar.SUNDAY) ? "Выходной" : "Уроков нет";
                detail = "Хорошего дня!";
            } else {
                boolean found = false;
                for (int i = 0; i < lessons.length(); i++) {
                    JSONObject lesson = lessons.getJSONObject(i);
                    String startText = lesson.optString("start", "");
                    String endText = lesson.optString("end", "");
                    int start = parseMinutes(startText);
                    int end = parseMinutes(endText);
                    if (start < 0 || end <= start) continue;

                    String name = lesson.optString("name", lesson.optString("label", "Урок"));
                    if (now >= start && now < end) {
                        status = "Сейчас: " + name;
                        detail = "До конца: " + (end - now) + " мин.";
                        found = true;
                        break;
                    }
                    if (now < start) {
                        status = "Далее: " + name;
                        detail = "Начало в " + startText + " · через " + (start - now) + " мин.";
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    status = "Уроки закончились";
                    detail = "Отдыхайте!";
                }
            }
        } catch (Exception ignored) {
            status = "Откройте приложение";
            detail = "Обновите расписание";
        }

        views.setTextViewText(R.id.widget_status, status);
        views.setTextViewText(R.id.widget_time, detail);

        Intent openApp = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (openApp != null) {
            PendingIntent pending = PendingIntent.getActivity(
                context, 0, openApp,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
            views.setOnClickPendingIntent(R.id.widget_status, pending);
            views.setOnClickPendingIntent(R.id.widget_time, pending);
        }
        manager.updateAppWidget(id, views);
    }

    private static int parseMinutes(String value) {
        try {
            String[] parts = value.split(":");
            if (parts.length != 2) return -1;
            int hour = Integer.parseInt(parts[0]);
            int minute = Integer.parseInt(parts[1]);
            if (hour < 0 || hour > 23 || minute < 0 || minute > 59) return -1;
            return hour * 60 + minute;
        } catch (Exception e) {
            return -1;
        }
    }
}
