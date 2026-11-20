import java.util.List;
import java.util.ArrayList;

// A course with its year, instructor, hours and student count; split into theory and lab sessions.
public class Course {
    private final String code;
    private final String title;
    private final int yearGroup;
    private final Instructor instructor;
    private final int theoryHours;
    private final int labHours;
    private final int studentCount;
    private boolean labBeforeTheoryAllowed;
    private final List<Session> sessions;

    public Course(String code, String title, int yearGroup, Instructor instructor, int theoryHours, int labHours,
            int studentCount) {
        this.code = code;
        this.title = title;
        this.yearGroup = yearGroup;
        this.instructor = instructor;
        this.theoryHours = theoryHours;
        this.labHours = labHours;
        this.studentCount = studentCount;
        this.sessions = new ArrayList<>();
    }

    public void setLabBeforeTheoryAllowed(boolean labBeforeTheoryAllowed) {
        this.labBeforeTheoryAllowed = labBeforeTheoryAllowed;
    }

    public String getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    public int getYearGroup() {
        return yearGroup;
    }

    public Instructor getInstructor() {
        return instructor;
    }

    public int getTheoryHours() {
        return theoryHours;
    }

    public int getLabHours() {
        return labHours;
    }

    public int getStudentCount() {
        return studentCount;
    }

    public boolean isLabBeforeTheoryAllowed() {
        return labBeforeTheoryAllowed;
    }

    public List<Session> getSessions() {
        return sessions;
    }

    // Creates the theory and lab sessions from the hours.
    public void createSessions() {
        if (theoryHours > 0) {
            sessions.add(new Session(this, SessionType.THEORY, theoryHours));
        }
        if (labHours > 0) {
            sessions.add(new Session(this, SessionType.LAB, labHours));
        }
    }
}