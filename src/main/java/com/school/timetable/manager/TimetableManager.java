package com.school.timetable.manager;

import com.school.timetable.exception.ItemCurrentlyActiveException;
import com.school.timetable.model.ClassroomLesson;
import com.school.timetable.model.ScheduleEntry;
import com.school.timetable.database.TimetableDAOImpl;
import com.school.timetable.model.TimetableItem;

import java.sql.SQLException;
import java.time.DayOfWeek;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Manager class responsible for maintaining and querying school timetable entries.
 * <p>
 * Core domain methods are left as stubs with detailed instructions for implementation.
 */
public class TimetableManager {

    private final List<ScheduleEntry> lessons;


    public TimetableManager() {
        this.lessons = new ArrayList<>();

    }


     //return new ArrayList containing the lessons

    public List<ScheduleEntry> getLessons() throws SQLException, UnsupportedOperationException {
        TimetableDAOImpl data= new TimetableDAOImpl();
       return data.findAllLessons();

    }


     // Adds a new timetable entry after performing validation.

    public void addLesson(ScheduleEntry entry) throws ItemCurrentlyActiveException {
         TimetableDAOImpl data=new TimetableDAOImpl();
        try {

            data.saveLesson(entry);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


     // Removes an existing timetable entry.

    public void removeLesson(ScheduleEntry entry) throws SQLException {
        TimetableDAOImpl data = new TimetableDAOImpl();
        data.deleteLesson(entry.getItemId());

    }

    // Generate a timetable report.

    public Map<DayOfWeek, List<ScheduleEntry>> generateReport() {

        Map<DayOfWeek,List<ScheduleEntry>> report = new HashMap<>();
        try {
            List alllessones=getLessons();

            List monday=new ArrayList<ScheduleEntry>();
            List tuesday=new ArrayList<ScheduleEntry>();
            List wendesday=new ArrayList<ScheduleEntry>();
            List thursday=new ArrayList<ScheduleEntry>();
            List friday=new ArrayList<ScheduleEntry>();
            List saterday=new ArrayList<ScheduleEntry>();
            List sunday=new ArrayList<ScheduleEntry>();

           for(int i=0 ; i<getLessons().size()-1;i++) {
               DayOfWeek x = getLessons().get(i).getDay();

               switch (x) {
                   case MONDAY:
                       monday.add(getLessons().get(i));
                       break;
                   case TUESDAY:
                       tuesday.add(getLessons().get(i));
                       break;
                   case WEDNESDAY:
                       wendesday.add(getLessons().get(i));
                       break;
                   case THURSDAY:
                       thursday.add(getLessons().get(i));
                       break;
                   case FRIDAY:
                       tuesday.add(getLessons().get(i));
                       break;
                   case SATURDAY:
                       saterday.add(getLessons().get(i));
                       break;
                   case SUNDAY:
                       sunday.add(getLessons().get(i));
                       break;
                   default:
                       break;

               }
           }
            List listofdayes = new ArrayList<>();
            listofdayes.add(0,monday);
               listofdayes.add(1,tuesday);
               listofdayes.add(2,wendesday);
               listofdayes.add(3,thursday);
               listofdayes.add(4,friday);
               listofdayes.add(5,saterday);
               listofdayes.add(6,sunday);
            for (DayOfWeek day : DayOfWeek.values()){
                report.put(day, (List<ScheduleEntry>) listofdayes.get(day.getValue()-1));
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return report;
    }


    // Generate a timetable teacher schedule.
    public List<ScheduleEntry> generateTeacherSchedule(String teacherId) throws SQLException {
        TimetableDAOImpl data =new TimetableDAOImpl();
        try {
            return data.findClassroomLessonsByTeacher(teacherId);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // Update an existing timetable entry.
    public void updateLesson(ScheduleEntry entry, TimetableItem item) throws SQLException {
        TimetableDAOImpl data = new TimetableDAOImpl();
        data.updateLesson(entry.getItemId(),item);

    }

}
