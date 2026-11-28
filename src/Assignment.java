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

    // Returns true if this assignment covers the slot.
    public boolean covers(TimeSlot slot) {
        return (slot.getDay() == start.getDay() &&
                slot.getHour() >= start.getHour() &&
                slot.getHour() < start.getHour() + session.getHours());
    }

}
