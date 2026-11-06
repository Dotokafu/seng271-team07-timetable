// A session that could not be placed or was removed, with the problem type and the reason.
public class UnscheduledSession {
    private final Session session;
    private final ProblemType problemType;
    private final String reason;

    public UnscheduledSession(Session session, ProblemType problemType, String reason) {
        this.session = session;
        this.problemType = problemType;
        this.reason = reason;
    }

    public Session getSession() {
        return session;
    }

    public ProblemType getProblemType() {
        return problemType;
    }

    public String getReason() {
        return reason;
    }
}
