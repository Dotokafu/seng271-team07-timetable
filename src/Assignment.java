// A placed session: the session, the slot where it starts and its room.
public class Assignment {
    private final Session session;
    private final TimeSlot start;
    private final Room room;

    public Assignment(Session session, TimeSlot start, Room room) {
        this.session = session;
        this.start = start;
        this.room = room;
    }

    public Session getSession() {
        return session;
    }

    public TimeSlot getStart() {
        return start;
    }

    public Room getRoom() {
        return room;
    }

    // Returns true if this assignment covers the slot,
    // returns false for now, to be implemented in a later version.
    public boolean covers(TimeSlot slot) {
        return false;
    }

}
