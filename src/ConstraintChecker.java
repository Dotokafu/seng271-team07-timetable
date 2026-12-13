import java.util.ArrayList;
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

    // Returns the hard-rule violations (HC-01 to HC-09 and mandatory FIXED_ROOM) of placing the session.
    public List<Violation> checkHard(Session session, TimeSlot start, Room room) {
        List<Violation> violations = new ArrayList<>();
        Course course = session.getCourse();
        Instructor instructor = course.getInstructor();

        boolean instructorBusy = false;
        boolean roomBusy = false;
        boolean yearGroupBusy = false;
        boolean instructorUnavailable = false;
        boolean roomUnavailable = false;

        for (int h = 0; h < session.getHours(); h++) {
            TimeSlot slot = start.plusHours(h);
            if (timetable.isInstructorBusy(instructor, slot)) {
                instructorBusy = true;
            }
            if (timetable.isRoomBusy(room, slot)) {
                roomBusy = true;
            }
            if (timetable.isYearGroupBusy(course.getYearGroup(), slot)) {
                yearGroupBusy = true;
            }
            if (!instructor.isAvailable(slot)) {
                instructorUnavailable = true;
            }
            if (!room.isAvailable(slot)) {
                roomUnavailable = true;
            }
        }

        if (instructorBusy) {
            violations.add(new Violation(Rule.INSTRUCTOR_BUSY));
        }
        if (roomBusy) {
            violations.add(new Violation(Rule.ROOM_BUSY));
        }
        if (yearGroupBusy) {
            violations.add(new Violation(Rule.YEAR_GROUP_BUSY));
        }

        Violation workingHoursViolation = checkWorkingHours(session, start);
        if (workingHoursViolation != null) {
            violations.add(workingHoursViolation);
        }

        if (!room.hasCapacityFor(course.getStudentCount())) {
            violations.add(new Violation(Rule.ROOM_CAPACITY));
        }
        if (!room.hasType(session.getType().getRoomType())) {
            violations.add(new Violation(Rule.ROOM_TYPE));
        }
        if (instructorUnavailable) {
            violations.add(new Violation(Rule.INSTRUCTOR_UNAVAILABLE));
        }

        violations.addAll(checkRequests(session, start, room));

        if (roomUnavailable) {
            violations.add(new Violation(Rule.ROOM_UNAVAILABLE));
        }

        return violations;
    }
    
    // Returns the soft-rule warnings of placing the session at this slot;
    // returns an empty list for now, to be implemented in a later version.
    public List<Violation> checkSoft(Session session, TimeSlot start) {
        return new ArrayList<>();
    }
    
    // Returns the hard-rule violations of moving a placed session to a new slot and room.
    // The current assignment is taken out during the check, so the session does not
    // conflict with itself.
    public List<Violation> checkMove(Session session, TimeSlot newStart, Room newRoom) {
        List<Assignment> assignments = timetable.getAssignments();
        Assignment current = timetable.findAssignment(session);
        int index = assignments.indexOf(current);
        assignments.remove(index);
        List<Violation> violations = checkHard(session, newStart, newRoom);
        assignments.add(index, current);
        return violations;
    }
   
    // Returns the soft-rule warnings of the whole timetable, shown after generation;
    // returns an empty list for now, to be implemented in a later version.
    public List<Violation> checkAllSoft() {
        return new ArrayList<>();
    }
    
    // Returns an HC-04 violation if the session falls outside Mon-Fri 09:00-17:00.
    private Violation checkWorkingHours(Session session, TimeSlot start) {
        if (start.getHour() < 9 || start.getHour() + session.getHours() > 17) {
            return new Violation(Rule.WORKING_HOURS);
        }
        return null;
    }

    // Returns the violations of all mandatory special requests that apply to this session.
    private List<Violation> checkRequests(Session session, TimeSlot start, Room room) {
        List<Violation> violations = new ArrayList<>();
        for (SpecialRequest request : department.getRequests()) {
            if (request.isMandatory() && request.appliesTo(session)) {
                Violation violation = request.check(session, start, room);
                if (violation != null) {
                    violations.add(violation);
                }
            }
        }
        return violations;
    }

    // Returns the number of empty hours between the classes of a year group on that day;
    // returns 0 for now, to be implemented in a later version.
    private int countGaps(int yearGroup, Day day) {
        return 0;
    }

}
