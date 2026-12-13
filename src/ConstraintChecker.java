import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
    
    // Returns the soft-rule warnings (SC-01 to SC-03) of placing the session at this slot.
    public List<Violation> checkSoft(Session session, TimeSlot start) {
        List<Violation> warnings = new ArrayList<>();
        Course course = session.getCourse();

        if (session.getType() == SessionType.LAB && !course.isLabBeforeTheoryAllowed()) {
            for (Session other : course.getSessions()) {
                if (other.getType() == SessionType.THEORY) {
                    Assignment theory = timetable.findAssignment(other);
                    if (theory != null) {
                        int labDay = start.getDay().ordinal();
                        int theoryDay = theory.getStart().getDay().ordinal();
                        int theoryEndHour = theory.getStart().getHour() + other.getHours();
                        if (labDay < theoryDay || (labDay == theoryDay && start.getHour() < theoryEndHour)) {
                            warnings.add(new Violation(Rule.LAB_BEFORE_THEORY,
                                    session.getLabel() + " is scheduled before " + other.getLabel() + "."));
                        }
                    }
                    break;
                }
            }
        }

        Instructor instructor = course.getInstructor();
        if (!instructor.getPreferredSlots().isEmpty()) {
            for (int h = 0; h < session.getHours(); h++) {
                if (!instructor.isPreferred(start.plusHours(h))) {
                    warnings.add(new Violation(Rule.NOT_PREFERRED,
                            session.getLabel() + " is placed outside " + instructor.getName() + "'s preferred hours."));
                    break;
                }
            }
        }

        int gaps = countGaps(course.getYearGroup(), start.getDay(), start, session.getHours());
        if (gaps >= 2) {
            warnings.add(new Violation(Rule.YEAR_GROUP_GAP,
                    "Year " + course.getYearGroup() + " has a " + gaps + "-hour gap on " + start.getDay() + "."));
        }

        return warnings;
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
   
    // Returns the deduplicated soft-rule warnings of the whole timetable, shown after generation.
    public List<Violation> checkAllSoft() {
        Map<String, Violation> unique = new LinkedHashMap<>();
        for (Assignment a : timetable.getAssignments()) {
            for (Violation warning : checkSoft(a.getSession(), a.getStart())) {
                String key = warning.getRule().getCode() + ":" + warning.getMessage();
                unique.putIfAbsent(key, warning);
            }
        }
        return new ArrayList<>(unique.values());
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

    // Returns the number of empty hours between the classes of a year group on that day.
    private int countGaps(int yearGroup, Day day) {
        return countGaps(yearGroup, day, null, 0);
    }

    // Counts empty hours between the first and last occupied slot of a year group on that day,
    // treating the optional candidate block (extraStart, extraHours) as occupied as well.
    private int countGaps(int yearGroup, Day day, TimeSlot extraStart, int extraHours) {
        int first = -1;
        int last = -1;
        int occupied = 0;

        for (int hour = 9; hour < 17; hour++) {
            boolean isExtra = extraStart != null
                    && extraStart.getDay() == day
                    && hour >= extraStart.getHour()
                    && hour < extraStart.getHour() + extraHours;
            if (isExtra || timetable.isYearGroupBusy(yearGroup, new TimeSlot(day, hour))) {
                if (first == -1) {
                    first = hour;
                }
                last = hour;
                occupied++;
            }
        }

        if (occupied == 0) {
            return 0;
        }
        return (last - first + 1) - occupied;
    }

}
