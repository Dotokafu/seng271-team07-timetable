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

    // Returns true if this request applies to the given session;
    // returns false for now, to be implemented in a later version.
    @Override
    public boolean appliesTo(Session session) {
        return false;
    }

    // Returns a violation if the session is not placed at the requested start slot;
    // returns null for now, to be implemented in a later version.
    @Override
    public Violation check(Session session, TimeSlot start, Room room) {
        return null;
    }
}
