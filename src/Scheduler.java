import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// Runs the automatic scheduling algorithm: places every session into a time slot and a room.
public class Scheduler {
    private final Department department;
    private final Timetable timetable;
    private final ConstraintChecker checker;

    public Scheduler(Department department, Timetable timetable, ConstraintChecker checker) {
        this.department = department;
        this.timetable = timetable;
        this.checker = checker;
    }

    public Department getDepartment() {
        return department;
    }

    public Timetable getTimetable() {
        return timetable;
    }

    public ConstraintChecker getChecker() {
        return checker;
    }

    // Builds the timetable and returns one result per session.
    public List<SchedulingResult> generate() {
        timetable.clear();
        List<SchedulingResult> results = new ArrayList<>(scheduleFixedSessions());

        List<Session> fixedSessions = new ArrayList<>();
        for (SchedulingResult result : results) {
            fixedSessions.add(result.getSession());
        }

        List<Session> remaining = new ArrayList<>();
        for (Session session : department.getAllSessions()) {
            if (!fixedSessions.contains(session)) {
                remaining.add(session);
            }
        }

        for (Session session : sortSessions(remaining)) {
            results.add(scheduleSession(session));
        }
        return results;
    }

    // Suggests a conflict-free time slot for a NO ROOM session (classroom request email),
    // preferring a slot with no soft-constraint warnings; returns null if none is found.
    public TimeSlot suggestSlot(Session session) {
        for (FixedTimeRequest request : department.getFixedTimeRequests()) {
            if (request.isMandatory() && request.appliesTo(session)) {
                TimeSlot fixedStart = request.getStart();
                return isSlotFreeForSession(session, fixedStart) ? fixedStart : null;
            }
        }

        TimeSlot fallback = null;
        for (int hour = 9; hour + session.getHours() <= 17; hour++) {
            for (Day day : Day.values()) {
                TimeSlot start = new TimeSlot(day, hour);
                if (!isSlotFreeForSession(session, start)) {
                    continue;
                }
                if (checker.checkSoft(session, start).isEmpty()) {
                    return start;
                }
                if (fallback == null) {
                    fallback = start;
                }
            }
        }
        return fallback;
    }

    // Returns true if the session fits within working hours and neither the instructor
    // nor the year group is busy or unavailable during any hour of the block.
    private boolean isSlotFreeForSession(Session session, TimeSlot start) {
        if (start.getHour() < 9 || start.getHour() + session.getHours() > 17) {
            return false;
        }
        Course course = session.getCourse();
        Instructor instructor = course.getInstructor();
        for (int h = 0; h < session.getHours(); h++) {
            TimeSlot slot = start.plusHours(h);
            if (timetable.isInstructorBusy(instructor, slot)
                    || timetable.isYearGroupBusy(course.getYearGroup(), slot)
                    || !instructor.isAvailable(slot)) {
                return false;
            }
        }
        return true;
    }

    // Places mandatory fixed-time sessions only at their requested start.
    private List<SchedulingResult> scheduleFixedSessions() {
        List<SchedulingResult> results = new ArrayList<>();
        for (FixedTimeRequest request : department.getFixedTimeRequests()) {
            if (!request.isMandatory()) {
                continue;
            }

            Session session = null;
            for (Session candidate : request.getCourse().getSessions()) {
                if (candidate.getType() == request.getSessionType()) {
                    session = candidate;
                }
            }
            if (session == null) {
                continue;
            }

            List<Room> rooms = findCandidateRooms(session);
            if (rooms.isEmpty()) {
                results.add(unscheduled(session, true, ProblemType.NO_ROOM, noRoomReason(session), 0));
                continue;
            }

            TimeSlot start = request.getStart();
            List<Violation> violations = new ArrayList<>();
            SchedulingResult placed = null;
            int rejected = 0;
            for (Room room : rooms) {
                List<Violation> found = checker.checkHard(session, start, room);
                if (found.isEmpty()) {
                    timetable.assign(session, start, room);
                    placed = new SchedulingResult(session, true, timetable.findAssignment(session), null,
                            rejected, "fixed by request", checker.checkSoft(session, start));
                    break;
                }
                violations.addAll(found);
                rejected++;
            }

            if (placed != null) {
                results.add(placed);
            } else {
                results.add(unscheduled(session, true, ProblemType.CONSTRAINT,
                        "Fixed time conflict: " + mainReason(violations), rooms.size()));
            }
        }
        return results;
    }

    // Returns the sessions in order: most students first, theory first.
    private List<Session> sortSessions(List<Session> sessions) {
        List<Session> sorted = new ArrayList<>(sessions);
        sorted.sort(Comparator.comparingInt((Session s) -> s.getCourse().getStudentCount()).reversed()
                .thenComparing(Session::getType));
        return sorted;
    }

    // Returns suitable rooms, smallest first; empty means NO ROOM (FR-08).
    private List<Room> findCandidateRooms(Session session) {
        List<Room> candidates = new ArrayList<>();
        for (Room room : department.getRooms()) {
            if (room.isSuitableFor(session)) {
                candidates.add(room);
            }
        }
        candidates.sort(Comparator.comparingInt(Room::getCapacity));
        return candidates;
    }

    // Tries starts hour-first and rooms until all hard and soft rules hold; if there is none, uses the
    // first place that only breaks soft rules.
    private SchedulingResult scheduleSession(Session session) {
        List<Room> rooms = findCandidateRooms(session);
        if (rooms.isEmpty()) {
            return unscheduled(session, false, ProblemType.NO_ROOM, noRoomReason(session), 0);
        }

        List<Violation> violations = new ArrayList<>();
        int rejected = 0;
        TimeSlot fallbackStart = null;
        Room fallbackRoom = null;
        List<Violation> fallbackWarnings = null;

        for (int hour = 9; hour + session.getHours() <= 17; hour++) {
            for (Day day : Day.values()) {
                TimeSlot start = new TimeSlot(day, hour);
                for (Room room : rooms) {
                    List<Violation> found = checker.checkHard(session, start, room);
                    if (found.isEmpty()) {
                        List<Violation> softWarnings = checker.checkSoft(session, start);
                        if (softWarnings.isEmpty()) {
                            timetable.assign(session, start, room);
                            return new SchedulingResult(session, false, timetable.findAssignment(session), null,
                                    rejected, requestNote(session));
                        }
                        if (fallbackStart == null) {
                            fallbackStart = start;
                            fallbackRoom = room;
                            fallbackWarnings = softWarnings;
                        }
                    } else {
                        violations.addAll(found);
                        rejected++;
                    }
                }
            }
        }

        if (fallbackStart != null) {
            timetable.assign(session, fallbackStart, fallbackRoom);
            return new SchedulingResult(session, false, timetable.findAssignment(session), null,
                    rejected, requestNote(session), fallbackWarnings);
        }

        if (violations.isEmpty()) {
            return unscheduled(session, false, ProblemType.CONSTRAINT,
                    new Violation(Rule.WORKING_HOURS).toString(), 0);
        }

        boolean onlyRoomRules = true;
        for (Violation violation : violations) {
            if (!violation.getRule().isRoomRule()) {
                onlyRoomRules = false;
            }
        }
        ProblemType type = onlyRoomRules ? ProblemType.NO_ROOM : ProblemType.CONSTRAINT;
        return unscheduled(session, false, type, mainReason(violations), rejected);
    }

    // Records the session as unscheduled and returns its result.
    private SchedulingResult unscheduled(Session session, boolean fixed, ProblemType type, String reason,
            int rejected) {
        UnscheduledSession problem = new UnscheduledSession(session, type, reason);
        timetable.addUnscheduled(problem);
        return new SchedulingResult(session, fixed, null, problem, rejected, null);
    }

    // Returns the NO ROOM reason, e.g. no laboratory with capacity >= 70.
    private String noRoomReason(Session session) {
        RoomType type = session.getType().getRoomType();
        String typeName = type.name().toLowerCase();
        for (Room room : department.getRooms()) {
            if (room.hasType(type)) {
                return new Violation(Rule.ROOM_CAPACITY,
                        "no " + typeName + " with capacity >= " + session.getCourse().getStudentCount()).toString();
            }
        }
        return new Violation(Rule.ROOM_TYPE, "no " + typeName + " in the room list").toString();
    }

    // Returns the first violation a new room cannot solve, else the first.
    private String mainReason(List<Violation> violations) {
        for (Violation violation : violations) {
            if (!violation.getRule().isRoomRule()) {
                return violation.toString();
            }
        }
        return violations.get(0).toString();
    }

    // Returns a note if the session has a mandatory fixed-room request.
    private String requestNote(Session session) {
        for (SpecialRequest request : department.getRequests()) {
            if (request instanceof FixedRoomRequest fixedRoom && fixedRoom.isMandatory()
                    && fixedRoom.getCourse() == session.getCourse()
                    && fixedRoom.getSessionType() == session.getType()) {
                return "special request: must use " + fixedRoom.getRoom().getId();
            }
        }
        return null;
    }
}
