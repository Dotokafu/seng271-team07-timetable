// The result of scheduling one session, used for the generation report.
public class SchedulingResult {
    private final Session session;
    private final boolean fixed;
    private final Assignment assignment;
    private final UnscheduledSession problem;
    private final int rejectedAttempts;
    private final String note;

    public SchedulingResult(Session session, boolean fixed, Assignment assignment, UnscheduledSession problem,
            int rejectedAttempts, String note) {
        this.session = session;
        this.fixed = fixed;
        this.assignment = assignment;
        this.problem = problem;
        this.rejectedAttempts = rejectedAttempts;
        this.note = note;
    }

    public Session getSession() {
        return session;
    }

    public boolean isFixed() {
        return fixed;
    }

    public Assignment getAssignment() {
        return assignment;
    }

    public UnscheduledSession getProblem() {
        return problem;
    }

    public int getRejectedAttempts() {
        return rejectedAttempts;
    }

    public String getNote() {
        return note;
    }

    // Returns true if the session was placed.
    public boolean isPlaced() {
        return assignment != null;
    }

}
