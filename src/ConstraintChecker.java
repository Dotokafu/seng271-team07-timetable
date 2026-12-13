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
    // The current assignment of the session is ignored, so a move can be checked as well.
    public List<Violation> checkSoft(Session session, TimeSlot start) {
        List<Violation> warnings = new ArrayList<>();
        Course course = session.getCourse();

        Violation orderWarning = checkTheoryBeforeLab(session, start);
        if (orderWarning != null) {
            warnings.add(orderWarning);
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

        int gaps = countGaps(session, start);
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

    // Returns an SC-01 warning if the lab of the course would start before its theory ends.
    private Violation checkTheoryBeforeLab(Session session, TimeSlot start) {
        Course course = session.getCourse();
        if (course.isLabBeforeTheoryAllowed()) {
            return null;
        }
        for (Session other : course.getSessions()) {
            Assignment placed = timetable.findAssignment(other);
            if (other.getType() == session.getType() || placed == null) {
                continue;
            }
            boolean isLab = session.getType() == SessionType.LAB;
            Session lab = isLab ? session : other;
            Session theory = isLab ? other : session;
            TimeSlot labStart = isLab ? start : placed.getStart();
            TimeSlot theoryStart = isLab ? placed.getStart() : start;
            int days = labStart.getDay().compareTo(theoryStart.getDay());
            if (days < 0 || (days == 0 && labStart.getHour() < theoryStart.getHour() + theory.getHours())) {
                return new Violation(Rule.LAB_BEFORE_THEORY,
                        lab.getLabel() + " is scheduled before " + theory.getLabel() + ".");
            }
        }
        return null;
    }

    // Returns the longest run of empty hours between the classes of the year group on that day
    // if the session is placed at this slot.
    private int countGaps(Session session, TimeSlot start) {
        Assignment candidate = new Assignment(session, start, null);
        int longest = 0;
        int lastOccupied = -1;
        for (int hour = 9; hour < 17; hour++) {
            TimeSlot slot = new TimeSlot(start.getDay(), hour);
            boolean occupied = candidate.covers(slot);
            for (Assignment other : timetable.getAssignmentsForYear(session.getCourse().getYearGroup())) {
                if (other.getSession() != session && other.covers(slot)) {
                    occupied = true;
                }
            }
            if (occupied) {
                if (lastOccupied != -1) {
                    longest = Math.max(longest, hour - lastOccupied - 1);
                }
                lastOccupied = hour;
            }
        }
        return longest;
    }

}
