package com.school.timetable.model;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Final subclass representing an in-person physical classroom lesson.
 */
public final class ClassroomLesson extends TimetableItem {

    private final LocationData location;
    private final String teacherId;
    private RoomStatus roomStatus;

    public ClassroomLesson(String itemId, Duration duration, DayOfWeek day, LocalTime startTime,
                           SubjectType subject, EntryStatus status,
                           LocationData location, String teacherId, RoomStatus roomStatus) {
        super(itemId, duration, day, startTime, subject, status);
        this.location = location;
        this.teacherId = teacherId;
        this.roomStatus = roomStatus;
    }

    public LocationData getLocation() {
        return location;
    }

    public String getTeacherId() {
        return teacherId;
    }

    public RoomStatus getRoomStatus() {
        return roomStatus;
    }

    public void setRoomStatus(RoomStatus roomStatus) {
        this.roomStatus = roomStatus;
    }

    @Override
    public boolean isAvailable() {
        if(getRoomStatus().getDisplayName().equals("Available") && ! getLocation().capacity().equals("0") && ! getLocation().capacity().isEmpty()){
            return true;
        }
        else {
            return false;
        }

    }

    @Override
    public String getSpecifics() {
        return "Room: "+getLocation().roomNumber()+" "+getLocation().building()+" Room Status: "+getRoomStatus() + " Teacher ID: "+getTeacherId();

    }

    @Override
    public String toString() {
        String locStr = location != null ? location.roomNumber() : "TBD";
        return String.format("[Classroom] %s | %s | %s %s | Room: %s | Teacher: %s [%s]",
                itemId, subject != null ? subject.getDisplayName() : "N/A",
                day, startTime, locStr, teacherId, status);
    }
}
