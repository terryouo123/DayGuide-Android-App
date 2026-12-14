package com.weatherappproject;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;


import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CalendarFragment extends Fragment {

    private TextView monthYearText;
    private GridView calendarGridView;
    private Button prevMonth, nextMonth;
    private Calendar currentCalendar;
    private CalendarAdapter adapter;
    private List<CalendarDay> calendarDays = new ArrayList<>();

    private AppDatabase db;
    private ExecutorService executor = Executors.newSingleThreadExecutor();
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_calendar, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);


        monthYearText = view.findViewById(R.id.monthYearText);
        calendarGridView = view.findViewById(R.id.calendarGridView);
        prevMonth = view.findViewById(R.id.prevMonthButton);
        nextMonth = view.findViewById(R.id.nextMonthButton);


        db = AppDatabase.getInstance(requireContext());

        // 初始化為香港時間
        currentCalendar = Calendar.getInstance(TimeZone.getTimeZone("Asia/Hong_Kong"), Locale.US);
        currentCalendar.set(Calendar.DAY_OF_MONTH, 1); // 設為當月第一天，方便顯示

        updateCalendar();

        prevMonth.setOnClickListener(v -> {
            currentCalendar.add(Calendar.MONTH, -1);
            updateCalendar();
        });

        nextMonth.setOnClickListener(v -> {
            currentCalendar.add(Calendar.MONTH, 1);
            updateCalendar();
        });

        calendarGridView.setOnItemClickListener((parent, view1, position, id) -> {
            CalendarDay day = calendarDays.get(position);
            if (day.isCurrentMonth) {
                showEventDialog(day.date);
            }
        });
    }

    private void updateCalendar() {
        // 顯示年月
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月", Locale.getDefault());
        sdf.setTimeZone(TimeZone.getTimeZone("Asia/Hong_Kong"));
        monthYearText.setText(sdf.format(currentCalendar.getTime()));

        // 在背景執行緒查詢該月事件
        executor.execute(() -> {
            Calendar start = (Calendar) currentCalendar.clone();
            start.set(Calendar.DAY_OF_MONTH, 1);
            start.set(Calendar.HOUR_OF_DAY, 0);
            start.set(Calendar.MINUTE, 0);
            start.set(Calendar.SECOND, 0);
            start.set(Calendar.MILLISECOND, 0);

            Calendar end = (Calendar) start.clone();
            end.add(Calendar.MONTH, 1);
            end.add(Calendar.MILLISECOND, -1);

            List<Event> events = db.eventDao().getEventsBetween(start.getTimeInMillis(), end.getTimeInMillis());

            // 建立日曆格子資料
            calendarDays.clear();
            Calendar cal = (Calendar) start.clone();

            // 移到該月第一天的星期幾（例如週日=1,週六=7）
            int firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK);
            // 往前補齊空白格子（從週日開始）
            cal.add(Calendar.DAY_OF_MONTH, 1 - firstDayOfWeek);

            // 產生6週共42格
            for (int i = 0; i < 42; i++) {
                CalendarDay day = new CalendarDay();
                day.date = (Calendar) cal.clone();
                day.isCurrentMonth = (cal.get(Calendar.MONTH) == currentCalendar.get(Calendar.MONTH));
                // 找出當天的事件
                day.events = new ArrayList<>();
                for (Event e : events) {
                    Calendar eCal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Hong_Kong"));
                    eCal.setTimeInMillis(e.date);
                    if (eCal.get(Calendar.YEAR) == cal.get(Calendar.YEAR) &&
                            eCal.get(Calendar.MONTH) == cal.get(Calendar.MONTH) &&
                            eCal.get(Calendar.DAY_OF_MONTH) == cal.get(Calendar.DAY_OF_MONTH)) {
                        day.events.add(e);
                    }
                }
                calendarDays.add(day);
                cal.add(Calendar.DAY_OF_MONTH, 1);
            }

            mainHandler.post(() -> {
                adapter = new CalendarAdapter(requireContext(), calendarDays);
                calendarGridView.setAdapter(adapter);
            });
        });
    }

    private void showEventDialog(Calendar selectedDate) {
        // 顯示新增/編輯事件對話框
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("New Item");

        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_event, null);
        EditText titleInput = dialogView.findViewById(R.id.eventTitle);
        RadioGroup tagGroup = dialogView.findViewById(R.id.tagGroup);
        Button setReminderButton = dialogView.findViewById(R.id.setReminderButton);
        TextView reminderPreview = dialogView.findViewById(R.id.reminderPreview);
        Button clearReminderButton = dialogView.findViewById(R.id.clearReminderButton);

        // 預設選擇標籤（功課）
        RadioButton defaultTag = dialogView.findViewById(R.id.tagHomework);
        defaultTag.setChecked(true);

        final long[] reminderTime = {0}; // 預設無提醒

        setReminderButton.setOnClickListener(v -> {
            // 選擇日期與時間
            Calendar now = Calendar.getInstance(TimeZone.getTimeZone("Asia/Hong_Kong"));
            DatePickerDialog datePicker = new DatePickerDialog(requireContext(),
                    (view, year, month, dayOfMonth) -> {
                        TimePickerDialog timePicker = new TimePickerDialog(requireContext(),
                                (view1, hourOfDay, minute) -> {
                                    Calendar reminderCal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Hong_Kong"));
                                    reminderCal.set(year, month, dayOfMonth, hourOfDay, minute, 0);
                                    reminderTime[0] = reminderCal.getTimeInMillis();
                                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault());
                                    sdf.setTimeZone(TimeZone.getTimeZone("Asia/Hong_Kong"));
                                    reminderPreview.setText("Reminder：" + sdf.format(reminderCal.getTime()));
                                }, now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), true);
                        timePicker.show();
                    }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
            datePicker.show();
        });

        clearReminderButton.setOnClickListener(v -> {
            // 1. Reset the local variable
            reminderTime[0] = 0;
            reminderPreview.setText("Time not set");

            // 2. Delete the actual data from the database
            executor.execute(() -> {
                // You need a method in your DAO to delete by timestamp/date
                db.eventDao().deleteEventsByDay(selectedDate.getTimeInMillis());

                // 3. Refresh the UI on the main thread
                mainHandler.post(() -> {
                    updateCalendar(); // This removes the dots
                    Toast.makeText(requireContext(), "Events and Reminders cleared", Toast.LENGTH_SHORT).show();
                });
            });
        });

        builder.setView(dialogView);
        builder.setPositiveButton("Save", (dialog, which) -> {
            String title = titleInput.getText().toString().trim();
            if (title.isEmpty()) {
                Toast.makeText(requireContext(), "Cannot be blank", Toast.LENGTH_SHORT).show();
                return;
            }
            int selectedId = tagGroup.getCheckedRadioButtonId();
            int tag;
            if (selectedId == R.id.tagHomework) tag = 0;
            else if (selectedId == R.id.tagExam) tag = 1;
            else if (selectedId == R.id.tagImportant) tag = 2;
            else tag = 3; // work

            // 儲存事件到資料庫
            Event event = new Event(title, tag, selectedDate.getTimeInMillis(), reminderTime[0]);
            executor.execute(() -> {
                long id = db.eventDao().insert(event);
                event.id = (int) id;
                if (reminderTime[0] != 0) {
                    EventScheduler.scheduleReminder(requireContext(), event);
                } else {
                    EventScheduler.cancelReminder(requireContext(), event);
                }
                mainHandler.post(() -> {
                    updateCalendar(); // 刷新日曆
                    Toast.makeText(requireContext(), "Saved", Toast.LENGTH_SHORT).show();
                });
            });
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    // 內部類別，代表日曆中的一天
    public static class CalendarDay {
        public Calendar date;
        public boolean isCurrentMonth;
        public List<Event> events;
    }
}