// One theory or lab block of a course.
public class Session {
    private final Course course;
    private final SessionType type;
    private final int hours;

    public Session(Course course, SessionType type, int hours) {
        this.course = course;
        this.type = type;
        this.hours = hours;
    }

    public Course getCourse() {
        return course;
    }

    public SessionType getType() {
        return type;
    }

    public int getHours() {
        return hours;
    }

    // Returns the short name of the session, e.g. SENG201-T (theory) or SENG201-L (lab).
    public String getLabel() {
        if (type == SessionType.THEORY) {
            return course.getCode() + "-T";
        } else {
            return course.getCode() + "-L";
        }
    }
}
