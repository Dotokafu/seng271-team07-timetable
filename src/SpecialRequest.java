// Base class for a special scheduling request on a course, marked as mandatory or preferred.
public abstract class SpecialRequest {
    private final Course course;
    private final boolean mandatory;

    public SpecialRequest(Course course, boolean mandatory) {
        this.course = course;
        this.mandatory = mandatory;
    }

    public Course getCourse() {
        return course;
    }

    public boolean isMandatory() {
        return mandatory;
    }

    // Returns true if this request applies to the given session;
    // returns false for now, to be implemented in a later version.
    public boolean appliesTo(Session session) {
        return false;
    }

    public abstract Violation check(Session session, TimeSlot start, Room room);
}
