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

    // Returns true if this request applies to the given session (same course and session type).
    @Override
    public boolean appliesTo(Session session) {
        return super.appliesTo(session) && session.getType() == this.sessionType;
    }

    // Returns a violation if the session is not placed in the requested room.
    @Override
    public Violation check(Session session, TimeSlot start, Room room) {
        if (!appliesTo(session)) {
            return null;
        }
        if (room != null && this.room != null
                && room.getId().equals(this.room.getId())) {
            return null;
        }
        String requiredRoomId = (this.room != null) ? this.room.getId() : "unknown";
        return new Violation(
                "FIXED_ROOM",
                "FIXED_ROOM: Session must use room " + requiredRoomId + ".",
                isMandatory()
        );
    }
}
