// A request that requires or prefers a session to start at a specific time slot.
public class FixedTimeRequest extends SpecialRequest {
    private final SessionType sessionType;
    private final TimeSlot start;

    public FixedTimeRequest(Course course, boolean mandatory, SessionType sessionType, TimeSlot start) {
        super(course, mandatory);
        this.sessionType = sessionType;
        this.start = start;
    }

    public SessionType getSessionType() {
        return sessionType;
    }

    public TimeSlot getStart() {
        return start;
    }

    // Returns true if this request applies to the given session (same course and session type).
    @Override
    public boolean appliesTo(Session session) {
        return super.appliesTo(session) && session.getType() == this.sessionType;
    }

    // Returns an HC-08 violation if the session is not placed at the requested start slot.
    @Override
    public Violation check(Session session, TimeSlot start, Room room) {
        if (!appliesTo(session)) {
            return null;
        }
        if (start != null && this.start != null
                && start.getDay() == this.start.getDay()
                && start.getHour() == this.start.getHour()) {
            return null;
        }
        return new Violation("HC-08", "HC-08: Fixed-time request could not be met.", isMandatory());
    }
}
