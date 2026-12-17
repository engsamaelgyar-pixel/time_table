package com.school.timetable.database;

import com.school.timetable.model.*;

import java.sql.*;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Concrete implementation of TimetableDAO providing JDBC operations with MySQL.
 * Employs PreparedStatement, transactions, and modern Java pattern matching.
 */
public class TimetableDAOImpl implements TimetableDAO {

    @Override
    public void saveLesson(ScheduleEntry entry) throws SQLException {
        if (entry == null) return;

        String itemSql = """
                INSERT INTO timetable_items 
                    (item_id, item_type, subject, day_of_week, start_time, duration_minutes, status)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    subject = VALUES(subject),
                    day_of_week = VALUES(day_of_week),
                    start_time = VALUES(start_time),
                    duration_minutes = VALUES(duration_minutes),
                    status = VALUES(status)
                """;

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String type = (entry instanceof ClassroomLesson) ? "CLASSROOM" : "ONLINE";


                try (PreparedStatement ps = conn.prepareStatement(itemSql)) {
                    ps.setString(1, entry.getItemId());
                    ps.setString(2, type);
                    ps.setString(3, entry.getSubject().name());
                    ps.setString(4, entry.getDay().name());
                    ps.setTime(5, Time.valueOf(entry.getStartTime()));
                    ps.setInt(6, (int) entry.getDuration().toMinutes());
                    ps.setString(7, entry.getStatus().name());
                    ps.executeUpdate();
                }

                // Subclass-specific insertion
                if (entry instanceof ClassroomLesson cl) {
                    int locationId = getOrCreateLocation(conn, cl.getLocation());
                    String clSql = """
                            INSERT INTO classroom_lessons (item_id, location_id, teacher_id, room_status)
                            VALUES (?, ?, ?, ?)
                            ON DUPLICATE KEY UPDATE
                                location_id = VALUES(location_id),
                                teacher_id = VALUES(teacher_id),
                                room_status = VALUES(room_status)
                            """;
                    try (PreparedStatement ps = conn.prepareStatement(clSql)) {
                        ps.setString(1, cl.getItemId());
                        ps.setInt(2, locationId);
                        ps.setString(3, cl.getTeacherId());
                        ps.setString(4, cl.getRoomStatus() != null ? cl.getRoomStatus().name() : RoomStatus.AVAILABLE.name());
                        ps.executeUpdate();
                    }
                } else if (entry instanceof OnlineLesson ol) {
                    String olSql = """
                            INSERT INTO online_lessons (item_id, platform, meeting_url,init_attendees)
                            VALUES (?, ?, ?,?)
                            ON DUPLICATE KEY UPDATE
                                platform = VALUES(platform),
                                meeting_url = VALUES(meeting_url),
                                init_attendees=VALUES(init_attendees)
                            
                            """;
                    try (PreparedStatement ps = conn.prepareStatement(olSql)) {
                        ps.setString(1, ol.getItemId());
                        ps.setString(2, ol.getPlatform() != null ? ol.getPlatform().name() : PlatformType.TEAMS.name());
                        ps.setString(3, ol.getMeetingUrl());
                        ps.setInt(4, ol.getInit_attendees());
                        ps.executeUpdate();
                    }


                }

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public void deleteLesson(String itemId) throws SQLException {
        String sql = "DELETE FROM timetable_items WHERE item_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, itemId);
            ps.executeUpdate();
        }
    }

    @Override
    public List<ScheduleEntry> findAllLessons() throws SQLException {
        List<ScheduleEntry> results = new ArrayList<>();
        results.addAll(findAllClassroomLessons());
        results.addAll(findAllOnlineLessons());
        return results;
    }

    @Override
    public List<ScheduleEntry> findClassroomLessonsByTeacher(String teacherId) throws SQLException {
        String sql = """
                SELECT cl.item_id, ti.subject, ti.day_of_week, ti.start_time, ti.duration_minutes,
                        ti.status, cl.teacher_id, cl.room_status,
                       loc.building, loc.room_number, loc.capacity
                FROM timetable_items ti
                JOIN classroom_lessons cl ON ti.item_id = cl.item_id
                JOIN locations loc ON cl.location_id = loc.location_id
                WHERE teacher_id = ?
                """;
        List<ScheduleEntry> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, teacherId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapClassroomLesson(rs));
                }
            }
        }
        return list;
    }

    @Override
    public void updateLesson(String itemId, TimetableItem item)
            throws SQLException {
        String sql = """
                UPDATE timetable_items
                SET day_of_week = ?,
                    start_time = ?,
                    status = ?
                WHERE item_id = ?
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getDay().name());
            ps.setTime(2, Time.valueOf(item.getStartTime()));
            ps.setString(3, item.getStatus().name());
            ps.setString(4, itemId);
            ps.executeUpdate();
        }
    }

    // -------------------------------------------------------------------------
    // Helper Methods
    // -------------------------------------------------------------------------

    private List<ClassroomLesson> findAllClassroomLessons() throws SQLException {
        String sql = """
                SELECT cl.item_id, ti.subject, ti.day_of_week, ti.start_time, ti.duration_minutes,
                        ti.status, cl.teacher_id, cl.room_status,
                       loc.building, loc.room_number, loc.capacity
                FROM timetable_items ti
                JOIN classroom_lessons cl ON ti.item_id = cl.item_id
                JOIN locations loc ON cl.location_id = loc.location_id
                """;
        List<ClassroomLesson> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapClassroomLesson(rs));
            }
        }
        return list;
    }

    private List<OnlineLesson> findAllOnlineLessons() throws SQLException {
        String sql = """
                SELECT ti.item_id, ti.subject, ti.day_of_week, ti.start_time, ti.duration_minutes, 
                       ti.status, ol.platform, ol.meeting_url,ol.init_attendees
                FROM timetable_items ti
                JOIN online_lessons ol ON ti.item_id = ol.item_id
                """;
        List<OnlineLesson> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String itemId = rs.getString("item_id");
                SubjectType subject = SubjectType.valueOf(rs.getString("subject"));
                DayOfWeek day = DayOfWeek.valueOf(rs.getString("day_of_week"));
                LocalTime startTime = rs.getTime("start_time").toLocalTime();
                Duration duration = Duration.ofMinutes(rs.getInt("duration_minutes"));
                EntryStatus status = EntryStatus.valueOf(rs.getString("status"));
                PlatformType platform = PlatformType.valueOf(rs.getString("platform"));
                String meetingUrl = rs.getString("meeting_url");
                int init_attendees = rs.getInt("init_attendees");

                list.add(new OnlineLesson(itemId, duration, day, startTime, subject, status,
                        platform, meetingUrl, init_attendees));
            }
        }
        return list;
    }

    private ClassroomLesson mapClassroomLesson(ResultSet rs) throws SQLException {
        String itemId = rs.getString("item_id");
        SubjectType subject = SubjectType.valueOf(rs.getString("subject"));
        DayOfWeek day = DayOfWeek.valueOf(rs.getString("day_of_week"));
        LocalTime startTime = rs.getTime("start_time").toLocalTime();
        Duration duration = Duration.ofMinutes(rs.getInt("duration_minutes"));
        EntryStatus status = EntryStatus.valueOf(rs.getString("status"));

        String teacherId = rs.getString("teacher_id");
        RoomStatus roomStatus = RoomStatus.valueOf(rs.getString("room_status"));
        LocationData location = new LocationData(
                rs.getString("building"),
                rs.getString("room_number"),
                String.valueOf(rs.getInt("capacity"))
        );

        return new ClassroomLesson(itemId, duration, day, startTime, subject, status,
                location, teacherId, roomStatus);
    }


    private int getOrCreateLocation(Connection conn, LocationData loc) throws SQLException {
        if (loc == null) return 1;

        String selectSql = "SELECT location_id FROM locations WHERE building = ? AND room_number = ?";
        try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
            ps.setString(1, loc.building());
            ps.setString(2, loc.roomNumber());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("location_id");
                }
            }
        }

        String insertSql = "INSERT INTO locations (building, room_number, capacity) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, loc.building());
            ps.setString(2, loc.roomNumber());
            int cap = 30;
            try {
                cap = Integer.parseInt(loc.capacity());
            } catch (Exception ignored) {
            }
            ps.setInt(3, cap);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 1;
    }


}
