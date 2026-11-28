import java.util.List;
import java.util.ArrayList;

// Holds all data loaded from the input files: courses, instructors, rooms and special requests.
public class Department {
    private final List<Course> courses;
    private final List<Instructor> instructors;
    private final List<Room> rooms;
    private final List<SpecialRequest> requests;

    public Department() {
        this.courses = new ArrayList<>();
        this.instructors = new ArrayList<>();
        this.rooms = new ArrayList<>();
        this.requests = new ArrayList<>();
    }

    public List<Course> getCourses() {
        return courses;
    }

    public List<Instructor> getInstructors() {
        return instructors;
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public List<SpecialRequest> getRequests() {
        return requests;
    }

    public void addCourse(Course course) {
        courses.add(course);
    }

    public void addInstructor(Instructor instructor) {
        instructors.add(instructor);
    }

    public void addRoom(Room room) {
        rooms.add(room);
    }

    public void addRequest(SpecialRequest request) {
        requests.add(request);
    }

    // Returns the course with the given code, or null if not found.
    public Course findCourse(String code) {
        for (Course course : courses) {
            if (course.getCode().equals(code)) {
                return course;
            }
        }
        return null;
    }

    // Returns the instructor with the given ID, or null if not found.
    public Instructor findInstructor(String id) {
        for (Instructor instructor : instructors) {
            if (instructor.getId().equals(id)) {
                return instructor;
            }
        }
        return null;
    }

    // Returns the room with the given ID, or null if not found.
    public Room findRoom(String id) {
        for (Room room : rooms) {
            if (room.getId().equals(id)) {
                return room;
            }
        }
        return null;
    }

    // Returns the session with the given label, or null if not found.
    public Session findSession(String label) {
        for (Session session : getAllSessions()) {
            if (session.getLabel().equals(label)) {
                return session;
            }
        }
        return null;
    }

    // Returns the theory and lab sessions of all courses in one list.
    public List<Session> getAllSessions() {
        List<Session> allSessions = new ArrayList<>();
        for (Course course : courses) {
            allSessions.addAll(course.getSessions());
        }
        return allSessions;
    }

    // Returns only the fixed-time requests, which are scheduled first.
    public List<FixedTimeRequest> getFixedTimeRequests() {
        List<FixedTimeRequest> fixedTimeRequests = new ArrayList<>();
        for (SpecialRequest request : requests) {
            if (request instanceof FixedTimeRequest fixedTime) {
                fixedTimeRequests.add(fixedTime);
            }
        }
        return fixedTimeRequests;
    }

    public void clear() {
        courses.clear();
        instructors.clear();
        rooms.clear();
        requests.clear();
    }

}