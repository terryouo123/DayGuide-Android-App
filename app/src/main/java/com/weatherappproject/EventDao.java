package com.weatherappproject;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface EventDao {
    @Insert
    long insert(Event event);


    @Update
    void update(Event event);


    @Query("SELECT * FROM events WHERE date BETWEEN :start AND :end")
    List<Event> getEventsBetween(long start, long end);


    @Query("DELETE FROM events WHERE date = :dateInMillis")
    void deleteEventsByDay(long dateInMillis);
}