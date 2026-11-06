import java.util.List;

// Checks the hard and soft scheduling rules against the current timetable.
public class ConstraintChecker {
    private final Department department;
    private final Timetable timetable;

    public ConstraintChecker(Department department, Timetable timetable) {
        this.department = department;
        this.timetable = timetable;
    }

    public Department getDepartment() {
        return department;
    }

    public Timetable getTimetable() {
        return timetable;
    }

    // Returns the hard-rule violations of placing the session at this slot and room;
    // returns null for now, to be implemented in a later version.
    public List<Violation> checkHard(Session session, TimeSlot start, Room room) {
        return null;
    }
    
    // Returns the soft-rule warnings of placing the session at this slot;
    // returns null for now, to be implemented in a later version.
    public List<Violation> checkSoft(Session session, TimeSlot start) {
        return null;
    }
    
    // Returns the hard-rule violations of moving the session to a new slot and room;
    // returns null for now, to be implemented in a later version.
    public List<Violation> checkMove(Session session, TimeSlot newStart, Room newRoom) {
        return null;
    }
   
    // Returns the soft-rule warnings of the whole timetable, shown after generation;
    // returns null for now, to be implemented in a later version.
    public List<Violation> checkAllSoft() {
        return null;
    }
    
    // Returns a violation if the session would end after 17:00;
    // returns null for now, to be implemented in a later version.
    private Violation checkWorkingHours(Session session, TimeSlot start) {
        return null;
    }

    // Returns the violations of the special requests that apply to this session;
    // returns null for now, to be implemented in a later version.
    private List<Violation> checkRequests(Session session, TimeSlot start, Room room) {
        return null;
    }

    // Returns the number of empty hours between the classes of a year group on that day;
    // returns 0 for now, to be implemented in a later version.
    private int countGaps(int yearGroup, Day day) {
        return 0;
    }

}
