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

    // Returns true if this request belongs to the same course as the given session.
    public boolean appliesTo(Session session) {
        if (session == null || session.getCourse() == null || course == null) {
            return false;
        }
        return course.getCode().equals(session.getCourse().getCode());
    }

    public abstract Violation check(Session session, TimeSlot start, Room room);
}
