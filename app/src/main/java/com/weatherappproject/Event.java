package com.weatherappproject;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "events")
public class Event {
    public static Event Event;
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String title;           // 標題
    public int tag;                 // 0=功課(紅),1=考試(橙),2=重要事項(黃),3=工作(綠)
    public long date;               // 事件日期（毫秒，只存年月日，時間為00:00）
    public long reminderTime;       // 提醒時間（毫秒，若未設定則為0）

    // 建構子（Room 需要）
    public Event() {}

    public Event(String title, int tag, long date, long reminderTime) {
        this.title = title;
        this.tag = tag;
        this.date = date;
        this.reminderTime = reminderTime;
    }
}