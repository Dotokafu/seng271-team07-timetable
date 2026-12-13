import java.util.ArrayList;
import java.util.List;

// The result of scheduling one session, used for the generation report.
public class SchedulingResult {
    private final Session session;
    private final boolean fixed;
    private final Assignment assignment;
    private final UnscheduledSession problem;
    private final int rejectedAttempts;
    private final String note;
    private final List<Violation> warnings;

    public SchedulingResult(Session session, boolean fixed, Assignment assignment, UnscheduledSession problem,
            int rejectedAttempts, String note) {
        this(session, fixed, assignment, problem, rejectedAttempts, note, new ArrayList<>());
    }

    public SchedulingResult(Session session, boolean fixed, Assignment assignment, UnscheduledSession problem,
            int rejectedAttempts, String note, List<Violation> warnings) {
        this.session = session;
        this.fixed = fixed;
        this.assignment = assignment;
        this.problem = problem;
        this.rejectedAttempts = rejectedAttempts;
        this.note = note;
        this.warnings = warnings != null ? warnings : new ArrayList<>();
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

    public List<Violation> getWarnings() {
        return warnings;
    }

    // Returns true if the session was placed.
    public boolean isPlaced() {
        return assignment != null;
    }

}
