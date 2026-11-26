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
        if (session == null || session.getCourse() == null) {
            return violations;
        }

        Course course = session.getCourse();
        Instructor instructor = course.getInstructor();

        boolean instructorBusy = false;
        boolean roomBusy = false;
        boolean yearGroupBusy = false;
        boolean instructorUnavailable = false;
        boolean roomUnavailable = false;

        if (start != null && session.getHours() > 0) {
            for (int h = 0; h < session.getHours(); h++) {
                TimeSlot slot = (h == 0) ? start : start.plusHours(h);
                if (slot == null) {
                    continue;
                }

                if (timetable != null) {
                    if (instructor != null && timetable.isInstructorBusy(instructor, slot)) {
                        instructorBusy = true;
                    }
                    if (room != null && timetable.isRoomBusy(room, slot)) {
                        roomBusy = true;
                    }
                    if (timetable.isYearGroupBusy(course.getYearGroup(), slot)) {
                        yearGroupBusy = true;
                    }
                }

                if (instructor != null && !instructor.isAvailable(slot)) {
                    instructorUnavailable = true;
                }
                if (room != null && !room.isAvailable(slot)) {
                    roomUnavailable = true;
                }
            }
        }

        if (instructorBusy) {
            violations.add(new Violation("HC-01", "HC-01: Instructor is busy at this time.", true));
        }
        if (roomBusy) {
            violations.add(new Violation("HC-02", "HC-02: Room is already used at this time.", true));
        }
        if (yearGroupBusy) {
            violations.add(new Violation("HC-03", "HC-03: Year group already has a class at this time.", true));
        }

        Violation workingHoursViolation = checkWorkingHours(session, start);
        if (workingHoursViolation != null) {
            violations.add(workingHoursViolation);
        }

        if (room != null && !room.hasCapacityFor(course.getStudentCount())) {
            violations.add(new Violation("HC-05", "HC-05: No room with enough capacity.", true));
        }
        if (room != null && session.getType() != null && !room.hasType(session.getType().getRoomType())) {
            violations.add(new Violation("HC-06", "HC-06: Room type does not match session.", true));
        }
        if (instructorUnavailable) {
            violations.add(new Violation("HC-07", "HC-07: Instructor is unavailable at this time.", true));
        }

        for (Violation requestViolation : checkRequests(session, start, room)) {
            if (requestViolation.isHard()) {
                violations.add(requestViolation);
            }
        }

        if (roomUnavailable) {
            violations.add(new Violation("HC-09", "HC-09: Room is unavailable at this time.", true));
        }

        return violations;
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
    
    // Returns an HC-04 violation if the session falls outside Mon-Fri 09:00-17:00.
    private Violation checkWorkingHours(Session session, TimeSlot start) {
        if (session == null || start == null || start.getDay() == null
                || session.getHours() <= 0
                || start.getHour() < 9
                || start.getHour() + session.getHours() > 17) {
            return new Violation("HC-04", "HC-04: Session exceeds working hours (09:00-17:00).", true);
        }
        return null;
    }

    // Returns the violations of all special requests that apply to this session.
    private List<Violation> checkRequests(Session session, TimeSlot start, Room room) {
        List<Violation> violations = new ArrayList<>();
        if (department == null || session == null) {
            return violations;
        }
        for (SpecialRequest request : department.getRequests()) {
            if (request.appliesTo(session)) {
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
