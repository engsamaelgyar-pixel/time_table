package com.school.timetable.model;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.List;


public interface ScheduleEntry {

    String getItemId();

    DayOfWeek getDay();

    LocalTime getStartTime();

    Duration getDuration();

    SubjectType getSubject();

    EntryStatus getStatus();

    String getScheduledTime();

    boolean isAvailable();


    static Duration calculateTotalDuration(List<ScheduleEntry> entries) {
        Duration totalTime = entries.get(0).getDuration();
       for(int i=1 ; i<entries.size()-1 ; i++){
           totalTime=totalTime.plus(entries.get(i).getDuration());
       }
        return totalTime;

    }
}
