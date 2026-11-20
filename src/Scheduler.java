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

    // Generates the whole timetable: fixed-time sessions first, then the others in order;
    // to be implemented in a later version.
    public void generate() {
    }

    // Suggests a time slot for an unscheduled session, used in the classroom request email;
    // returns null for now, to be implemented in a later version.
    public TimeSlot suggestSlot(Session session) {
        return null;
    }

    // Places the sessions that have a mandatory fixed-time request;
    // to be implemented in a later version.
    private void scheduleFixedSessions() {
    }

    // Returns the sessions in scheduling order: most students first, theory before lab;
    // returns null for now, to be implemented in a later version.
    private List<Session> sortSessions(List<Session> sessions) {
        return null;
    }

    // Returns the rooms with the right type and enough capacity, smallest first (best fit).
    // An empty list means the session is NO ROOM (FR-08).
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

    // Tries to place one session and returns true if it was placed;
    // returns false for now, to be implemented in a later version.
    private boolean scheduleSession(Session session) {
        return false;
    }

}