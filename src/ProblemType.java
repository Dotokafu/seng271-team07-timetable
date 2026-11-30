// Why a session is unscheduled.
public enum ProblemType {
    NO_ROOM,
    CONSTRAINT,
    REMOVED;

    // Returns the name shown to the user, e.g. "NO ROOM".
    @Override
    public String toString() {
        return name().replace('_', ' ');
    }
}
