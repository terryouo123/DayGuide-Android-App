package com.weatherappproject;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class AlarmScheduler {
    private static final TimeZone HK_TIMEZONE = TimeZone.getTimeZone("Asia/Hong_Kong");

    /**
     * 設定指定儲存格的鬧鐘（若內容非空且時間可解析）
     */
    public static void setAlarm(Context context, int row, int col, String timeLabel, String content) {
        if (content == null || content.trim().isEmpty()) {
            cancelAlarm(context, row, col);
            return;
        }

        Calendar triggerTime = parseNextAlarmTime(timeLabel, col);
        if (triggerTime == null) {
            // 時間格式錯誤，無法設定
            return;
        }

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, AlarmReceiver.class);
        intent.putExtra("day", getDayName(col));
        intent.putExtra("timeLabel", timeLabel);
        intent.putExtra("content", content);
        intent.putExtra("row", row);
        intent.putExtra("col", col);

        int requestCode = row * 100 + col; // 唯一識別碼
        PendingIntent pendingIntent = PendingIntent.getBroadcast(context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // 檢查精確鬧鐘權限 (Android 12+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTime.getTimeInMillis(), pendingIntent);
            } else {
                // 無權限，可提示使用者開啟（此處省略）
            }
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerTime.getTimeInMillis(), pendingIntent);
        }
    }

    /**
     * 取消指定儲存格的鬧鐘
     */
    public static void cancelAlarm(Context context, int row, int col) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, AlarmReceiver.class);
        int requestCode = row * 100 + col;
        PendingIntent pendingIntent = PendingIntent.getBroadcast(context, requestCode, intent,
                PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent);
            pendingIntent.cancel();
        }
    }

    /**
     * 解析時間標籤並計算下一次觸發時間（提前一小時）
     * @param timeLabel 時間標籤，如 "8am", "2:30pm"
     * @param dayIndex 星期索引 (0=Monday)
     * @return 觸發時間的 Calendar (若解析失敗回傳 null)
     */
    private static Calendar parseNextAlarmTime(String timeLabel, int dayIndex) {
        try {
            SimpleDateFormat parser = new SimpleDateFormat("hha", Locale.US);
            Date date;
            try {
                date = parser.parse(timeLabel);
            } catch (ParseException e) {
                parser = new SimpleDateFormat("hh:mma", Locale.US);
                date = parser.parse(timeLabel);
            }

            Calendar timeCal = Calendar.getInstance(HK_TIMEZONE);
            timeCal.setTime(date);

            int hour = timeCal.get(Calendar.HOUR_OF_DAY);
            int minute = timeCal.get(Calendar.MINUTE);

            Calendar now = Calendar.getInstance(HK_TIMEZONE);
            Calendar target = Calendar.getInstance(HK_TIMEZONE);
            target.set(Calendar.HOUR_OF_DAY, hour);
            target.set(Calendar.MINUTE, minute);
            target.set(Calendar.SECOND, 0);
            target.set(Calendar.MILLISECOND, 0);

            // 計算到下一個目標星期的天數
            int targetDayOfWeek = dayIndex + 2; // Calendar.MONDAY = 2
            int currentDayOfWeek = now.get(Calendar.DAY_OF_WEEK);
            int dayDiff = targetDayOfWeek - currentDayOfWeek;
            if (dayDiff < 0) {
                dayDiff += 7;
            } else if (dayDiff == 0 && target.getTimeInMillis() <= now.getTimeInMillis()) {
                dayDiff = 7; // 今天但時間已過，改下週
            }
            target.add(Calendar.DAY_OF_MONTH, dayDiff);

            // 提前一小時
            target.add(Calendar.HOUR_OF_DAY, -1);
            return target;
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
        }
    }

    private static String getDayName(int index) {
        String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};
        return days[index];
    }
}