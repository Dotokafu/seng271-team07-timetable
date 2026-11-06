import java.util.List;

// A classroom or laboratory with its capacity and the slots when it cannot be used.
public class Room {
    private final String id;
    private final RoomType type;
    private final int capacity;
    private final List<TimeSlot> unavailableSlots;

    public Room(String id, RoomType type, int capacity, List<TimeSlot> unavailableSlots) {
        this.id = id;
        this.type = type;
        this.capacity = capacity;
        this.unavailableSlots = unavailableSlots;
    }

    public String getId() {
        return id;
    }

    public RoomType getType() {
        return type;
    }

    public int getCapacity() {
        return capacity;
    }

    public List<TimeSlot> getUnavailableSlots() {
        return unavailableSlots;
    }
    
    // Returns true if the room can hold this many students;
    // returns false for now, to be implemented in a later version.
    public boolean hasCapacityFor(int students) {
        return false;
    }

    // Returns true if the room is of the given type;
    // returns false for now, to be implemented in a later version.
    public boolean hasType(RoomType type) {
        return false;
    }
   
    // Returns true if the room is not unavailable at this slot;
    // returns false for now, to be implemented in a later version.
    public boolean isAvailable(TimeSlot slot) {
        return false;
    }
    
    // Returns true if the room has the right type and enough capacity for the session;
    // returns false for now, to be implemented in a later version.
    public boolean isSuitableFor(Session session) {
        return false;
    }
}