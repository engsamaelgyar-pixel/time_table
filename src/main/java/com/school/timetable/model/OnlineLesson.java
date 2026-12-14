package com.school.timetable.model;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Final subclass representing a virtual remote online lesson.
 */
public final class OnlineLesson extends TimetableItem {

    private final PlatformType platform;
    private final String meetingUrl;
    private final int init_attendees;

    public OnlineLesson(String itemId, Duration duration, DayOfWeek day, LocalTime startTime,
                        SubjectType subject, EntryStatus status,
                        PlatformType platform, String meetingUrl,int init_attendees) {
        super(itemId, duration, day, startTime, subject, status);
        this.platform = platform;
        this.meetingUrl = meetingUrl;
        this.init_attendees=init_attendees;
    }

    public PlatformType getPlatform() {
        return platform;
    }

    public String getMeetingPlatform() {
        return platform != null ? platform.getDisplayName() : "N/A";
    }

    public String getMeetingUrl() {
        return platform != null ? platform.getBaseUrl() : "N/A";
    }

    public int getInit_attendees(){
        return init_attendees;
    }


    @Override
    public boolean isAvailable() {
      if(getMeetingUrl().isEmpty()){
          return false;
      }
        return true;
    }

    @Override
    public String getSpecifics() {
        return "Platform: " + getMeetingPlatform() + " Meeting URL: " + getMeetingUrl() ;

    }

    @Override
    public String toString() {
        String platStr = platform != null ? platform.getDisplayName() : "Online";
        return String.format("[Online] %s | %s | %s %s | Platform: %s | URL: %s [%s]",
                itemId, subject != null ? subject.getDisplayName() : "N/A",
                day, startTime, platStr, meetingUrl, status);
    }
}
