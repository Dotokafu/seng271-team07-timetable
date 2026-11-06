import java.util.List;
import java.util.ArrayList;

// An instructor with the courses they teach and their unavailable and preferred time slots.
public class Instructor {
    private final String id;
    private final String name;
    private final List<Course> courses;
    private final List<TimeSlot> unavailableSlots;
    private final List<TimeSlot> preferredSlots;

    public Instructor(String id, String name, List<TimeSlot> unavailableSlots, List<TimeSlot> preferredSlots) {
        this.id = id;
        this.name = name;
        this.unavailableSlots = unavailableSlots;
        this.preferredSlots = preferredSlots;
        this.courses = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<Course> getCourses() {
        return courses;
    }

    public List<TimeSlot> getUnavailableSlots() {
        return unavailableSlots;
    }

    public List<TimeSlot> getPreferredSlots() {
        return preferredSlots;
    }

    // Returns true if the instructor can teach at this slot;
    // returns false for now, to be implemented in a later version.
    public boolean isAvailable(TimeSlot slot) {
        return false;
    }

    // Returns true if this slot is one of the instructor's preferred slots;
    // returns false for now, to be implemented in a later version.
    public boolean isPreferred(TimeSlot slot) {
        return false;
    }

    public void addCourse(Course course) {
        courses.add(course);
    }

    public void addUnavailableSlot(TimeSlot slot) {
        unavailableSlots.add(slot);
    }

}
