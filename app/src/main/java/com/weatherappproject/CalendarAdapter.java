package com.weatherappproject;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;



import java.util.Calendar;
import java.util.List;

public class CalendarAdapter extends BaseAdapter {
    private Context context;
    private List<com.weatherappproject.CalendarFragment.CalendarDay> days; // 自訂類別，包含日期和事件列表
    private LayoutInflater inflater;

    public CalendarAdapter(Context context, List<com.weatherappproject.CalendarFragment.CalendarDay> days) {
        this.context = context;
        this.days = days;
        inflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() { return days.size(); }

    @Override
    public Object getItem(int position) { return days.get(position); }

    @Override
    public long getItemId(int position) { return position; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.calendar_cell, parent, false);
            holder = new ViewHolder();
            holder.dateText = convertView.findViewById(R.id.dateText);
            holder.dotContainer = convertView.findViewById(R.id.dotContainer);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        holder.dotContainer.removeAllViews();

        com.weatherappproject.CalendarFragment.CalendarDay day = days.get(position);
        holder.dateText.setText(String.valueOf(day.date.get(Calendar.DAY_OF_MONTH)));

        // Now, ONLY add dots if this specific day actually has events in the database
        if (day.events != null && !day.events.isEmpty()) {
            for (Event event : day.events) {
                View dot = new View(context);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(15, 15);
                params.setMargins(2, 0, 2, 0);
                dot.setLayoutParams(params);

                int color;
                switch (event.tag) {
                    case 0: color = 0xFFFF0000; break; // HW
                    case 1: color = 0xFFFFA500; break; // Exam
                    case 2: color = 0xFF3F51B5; break; // Urgent
                    case 3: color = 0xFF00FF00; break; // Work
                    default: color = 0xFF888888;
                }
                dot.setBackgroundColor(color);
                holder.dotContainer.addView(dot);
            }
        }
        return convertView;
    }

    static class ViewHolder {
        TextView dateText;
        ViewGroup dotContainer; // 放置彩色點的容器（例如 LinearLayout）
    }
}