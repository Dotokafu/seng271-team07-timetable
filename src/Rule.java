// The scheduling rules from the SRS, each with its code, message and kind.
public enum Rule {
    INSTRUCTOR_BUSY("HC-01", "Instructor is busy at this time.", true, false),
    ROOM_BUSY("HC-02", "Room is already used at this time.", true, true),
    YEAR_GROUP_BUSY("HC-03", "Year group already has a class at this time.", true, false),
    WORKING_HOURS("HC-04", "Session exceeds working hours (09:00-17:00).", true, false),
    ROOM_CAPACITY("HC-05", "No room with enough capacity.", true, true),
    ROOM_TYPE("HC-06", "Room type does not match session.", true, true),
    INSTRUCTOR_UNAVAILABLE("HC-07", "Instructor is unavailable at this time.", true, false),
    FIXED_TIME("HC-08", "Fixed-time request could not be met.", true, false),
    ROOM_UNAVAILABLE("HC-09", "Room is unavailable at this time.", true, true),
    FIXED_ROOM("FIXED_ROOM", "Fixed-room request could not be met.", true, false),
    LAB_BEFORE_THEORY("SC-01", "Lab is scheduled before theory.", false, false),
    NOT_PREFERRED("SC-02", "Placed outside instructor's preferred hours.", false, false),
    YEAR_GROUP_GAP("SC-03", "Year group has a multi-hour gap on this day.", false, false);

    private final String code;
    private final String message;
    private final boolean hard;
    private final boolean roomRule;

    Rule(String code, String message, boolean hard, boolean roomRule) {
        this.code = code;
        this.message = message;
        this.hard = hard;
        this.roomRule = roomRule;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public boolean isHard() {
        return hard;
    }

    // Returns true if another room could solve this rule (used for NO ROOM).
    public boolean isRoomRule() {
        return roomRule;
    }
}
