import java.util.List;
import java.util.ArrayList;

// The generated timetable: placed sessions and unscheduled sessions.
public class Timetable {
    private final List<Assignment> assignments;
    private final List<UnscheduledSession> unscheduled;

    public Timetable() {
        this.assignments = new ArrayList<>();
        this.unscheduled = new ArrayList<>();
    }

    public List<Assignment> getAssignments() {
        return assignments;
    }

    public List<UnscheduledSession> getUnscheduled() {
        return unscheduled;
    }

    public void assign(Session session, TimeSlot start, Room room) {
        Assignment newAssignment = new Assignment(session, start, room);
        assignments.add(newAssignment);
    }

    // Moves the session to a new start slot and room by replacing its assignment;
    // to be implemented in a later version.
    public void move(Session session, TimeSlot newStart, Room newRoom) {

    }

    // Removes the session's assignment and adds it to the unscheduled list as
    // REMOVED;
    // to be implemented in a later version.
    public void remove(Session session) {

    }

    // Returns the assignment of the given session, or null if it is not placed.
    public Assignment findAssignment(Session session) {
        for (Assignment assignment : assignments) {
            if (assignment.getSession() == session) {
                return assignment;
            }
        }
        return null;
    }

    public void addUnscheduled(UnscheduledSession item) {
        unscheduled.add(item);
    }

    // Returns true if the instructor already teaches at this slot.
    public boolean isInstructorBusy(Instructor instructor, TimeSlot slot) {
        for (Assignment assignment : assignments) {
            if (assignment.covers(slot) && assignment.getSession().getCourse().getInstructor() == instructor) {
                return true;
            }
        }
        return false;
    }

    // Returns true if the room is already used at this slot.
    public boolean isRoomBusy(Room room, TimeSlot slot) {
        for (Assignment assignment : assignments) {
            if (assignment.covers(slot) && assignment.getRoom() == room) {
                return true;
            }
        }
        return false;
    }

    // Returns true if the year group already has a class at this slot.
    public boolean isYearGroupBusy(int yearGroup, TimeSlot slot) {
        for (Assignment assignment : assignments) {
            if (assignment.covers(slot) && assignment.getSession().getCourse().getYearGroup() == yearGroup) {
                return true;
            }
        }
        return false;
    }

    // Returns the assignments of one year group.
    public List<Assignment> getAssignmentsForYear(int yearGroup) {
        List<Assignment> result = new ArrayList<>();
        for (Assignment assignment : assignments) {
            if (assignment.getSession().getCourse().getYearGroup() == yearGroup) {
                result.add(assignment);
            }
        }
        return result;
    }

    public void clear() {
        assignments.clear();
        unscheduled.clear();
    }
}