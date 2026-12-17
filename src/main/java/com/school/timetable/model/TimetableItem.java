package com.school.timetable.model;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;


public abstract sealed class TimetableItem implements ScheduleEntry permits ClassroomLesson, OnlineLesson {

    protected static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    protected final String itemId;
    protected final Duration duration;
    protected final SubjectType subject;
    protected DayOfWeek day;
    protected LocalTime startTime;
    protected EntryStatus status;


    public TimetableItem(String itemId, Duration duration, DayOfWeek day, LocalTime startTime,
                         SubjectType subject, EntryStatus status) {
        this.itemId = itemId;
        this.duration = duration;
        this.day = day;
        this.startTime = startTime;
        this.subject = subject;
        this.status = status;

    }

    @Override
    public String getItemId() {
        return itemId;
    }

    @Override
    public Duration getDuration() {
        return duration;
    }

    @Override
    public DayOfWeek getDay() {
        return day;
    }

    public void setDay(DayOfWeek day) {
        this.day = day;
    }

    @Override
    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    @Override
    public SubjectType getSubject() {
        return subject;
    }

    @Override
    public EntryStatus getStatus() {
        return status;
    }

    public void setStatus(EntryStatus status) {
        this.status = status;
    }


    @Override
    public String getScheduledTime() {
        return "" + startTime.format(TIME_FORMATTER) + "-" + calculateEndTime().format(TIME_FORMATTER);
    }

    private LocalTime calculateEndTime() {
        long minutes = startTime.getMinute() + duration.toMinutes();
        LocalTime time;

        if (minutes <= 60) {
            time = startTime.plusMinutes(duration.toMinutes());
            return time;
        } else {
            time = startTime.plusHours(minutes / 60);
            time = time.minusMinutes(time.getMinute());
            time = time.plusMinutes(minutes % 60);
            return time;
        }

    }


    @Override
    public boolean isAvailable() {
        if (getStatus().getDisplayName().equals("Cancelled")) {
            return false;
        } else {
            return true;
        }
    }

    public abstract String getSpecifics();
}
