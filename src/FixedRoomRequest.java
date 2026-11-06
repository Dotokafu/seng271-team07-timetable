// A request that requires or prefers a session to be placed in a specific room.
public class FixedRoomRequest extends SpecialRequest {
    private final SessionType sessionType;
    private final Room room;

    public FixedRoomRequest(Course course, boolean mandatory, SessionType sessionType, Room room) {
        super(course, mandatory);
        this.sessionType = sessionType;
        this.room = room;
    }

    public SessionType getSessionType() {
        return sessionType;
    }

    public Room getRoom() {
        return room;
    }

    // Returns true if this request applies to the given session;
    // returns false for now, to be implemented in a later version.
    @Override
    public boolean appliesTo(Session session) {
        return false;
    }

    // Returns a violation if the session is not placed in the requested room;
    // returns null for now, to be implemented in a later version.
    @Override
    public Violation check(Session session, TimeSlot start, Room room) {
        return null;
    }
}
