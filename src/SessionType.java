// Type of a session; each session type knows which room type it needs.
public enum SessionType {
    THEORY(RoomType.CLASSROOM),
    LAB(RoomType.LABORATORY);

    private final RoomType roomType;

    SessionType(RoomType roomType) {
        this.roomType = roomType;
    }
    
    public RoomType getRoomType() {
        return roomType;
    }
}
