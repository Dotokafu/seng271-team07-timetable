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

    // Returns the course with the given code;
    // returns null for now, to be implemented in a later version.
    public Course findCourse(String code) {
        return null;
    }

    // Returns the instructor with the given ID;
    // returns null for now, to be implemented in a later version.
    public Instructor findInstructor(String id) {
        return null;
    }

    // Returns the room with the given ID;
    // returns null for now, to be implemented in a later version.
    public Room findRoom(String id) {
        return null;
    }

    // Returns the session with the given label;
    // returns null for now, to be implemented in a later version.
    public Session findSession(String label) {
        return null;
    }

    // Returns the theory and lab sessions of all courses in one list;
    // returns null for now, to be implemented in a later version.
    public List<Session> getAllSessions() {
        return null;
    }

    // Returns only the fixed-time requests, which are scheduled first;
    // returns null for now, to be implemented in a later version.
    public List<FixedTimeRequest> getFixedTimeRequests() {
        return null;
    }

    public void clear() {
        courses.clear();
        instructors.clear();
        rooms.clear();
        requests.clear();
    }

}