import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// Formats timetables, reports and classroom request emails, and saves them to files.
public class OutputWriter {
    private final Timetable timetable;
    private final String outputFolder;

    public OutputWriter(Timetable timetable, String outputFolder) {
        this.timetable = timetable;
        this.outputFolder = outputFolder;
    }

    public Timetable getTimetable() {
        return timetable;
    }

    public String getOutputFolder() {
        return outputFolder;
    }

    // Formats a summary of the timetable generation results (Screen 3) from detailed scheduling results.
    public String formatGenerationReport(List<SchedulingResult> results) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== AUTOMATIC TIMETABLE GENERATION ===\n\n");
        sb.append("--> Step 1/2: Processing fixed-time requests...\n\n");
        sb.append(formatStep(results, true));
        sb.append("--> Step 2/2: Scheduling remaining sessions...\n\n");
        sb.append(formatStep(results, false));

        int scheduled = 0;
        int warnings = 0;
        for (SchedulingResult result : results) {
            if (result.isPlaced()) {
                scheduled++;
            }
            warnings += result.getWarnings().size();
        }
        int total = results.size();
        int unscheduled = total - scheduled;

        sb.append("--------------------------------------------------\n");
        sb.append("SUMMARY: Total sessions: ").append(total)
                .append(" | Scheduled: ").append(scheduled)
                .append(" | Unscheduled: ").append(unscheduled)
                .append(" | Warnings: ").append(warnings).append('\n');
        sb.append("--------------------------------------------------\n");
        return sb.toString();
    }

    // Formats the results of one step: placed sessions first, then failed ones.
    private String formatStep(List<SchedulingResult> results, boolean fixed) {
        StringBuilder placed = new StringBuilder();
        StringBuilder failed = new StringBuilder();
        for (SchedulingResult result : results) {
            if (result.isFixed() != fixed) {
                continue;
            }
            if (result.isPlaced()) {
                placed.append(formatPlacedLine(result.getAssignment(), result.getRejectedAttempts(),
                        result.getNote())).append('\n');
                for (Violation warning : result.getWarnings()) {
                    placed.append("[WARN] ").append(warning.getRule().getCode())
                            .append(": ").append(warning.getMessage()).append('\n');
                }
            } else {
                failed.append(formatFailedLine(result.getSession(), result.getProblem())).append('\n');
            }
        }

        if (placed.isEmpty() && failed.isEmpty()) {
            return "(none)\n\n";
        }
        return placed.toString() + failed + "\n";
    }

    // Formats a successfully placed session line with optional note or rejected attempt count.
    private String formatPlacedLine(Assignment assignment, int rejectedAttempts, String note) {
        StringBuilder line = new StringBuilder("[OK]   " + formatAssignment(assignment));
        if (note != null && !note.isEmpty()) {
            line.append("  (").append(note).append(')');
        } else if (rejectedAttempts > 0) {
            line.append("  (after ").append(rejectedAttempts)
                    .append(rejectedAttempts == 1 ? " rejected attempt)" : " rejected attempts)");
        }
        return line.toString();
    }

    // Formats an assignment in one line, e.g. "SENG203-L - [Fri 09:00-11:00] - B202".
    public String formatAssignment(Assignment assignment) {
        Session session = assignment.getSession();
        int startHour = assignment.getStart().getHour();
        return String.format("%s - [%s %02d:00-%02d:00] - %s", session.getLabel(),
                shortDay(assignment.getStart().getDay()), startHour, startHour + session.getHours(),
                assignment.getRoom().getId());
    }

    // Formats an unscheduled session failure line with its reason and problem type tag.
    private String formatFailedLine(Session session, UnscheduledSession problem) {
        return String.format("[FAIL] %s - %s - %s", session.getLabel(), problem.getProblemType(),
                problem.getReason());
    }

    // Returns the 3-letter abbreviation of a working day.
    private String shortDay(Day day) {
        return switch (day) {
            case MONDAY -> "Mon";
            case TUESDAY -> "Tue";
            case WEDNESDAY -> "Wed";
            case THURSDAY -> "Thu";
            case FRIDAY -> "Fri";
        };
    }

    // Formats the weekly timetable of the given year group: a day/hour grid, then the
    // course code and title, instructor and room of every session, then the sessions
    // of that year that are not scheduled.
    public String formatYearTimetable(int yearGroup) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== WEEKLY TIMETABLE - YEAR ").append(yearGroup).append(" ===\n");
        List<Assignment> list = timetable.getAssignmentsForYear(yearGroup);
        list.sort(Comparator.comparing((Assignment a) -> a.getStart().getDay())
                .thenComparing(a -> a.getStart().getHour()));
        if (list.isEmpty()) {
            sb.append("No sessions scheduled for this year group.\n");
            sb.append(formatNotScheduled(yearGroup));
            return sb.toString();
        }

        sb.append(String.format("%-12s", "Time"));
        for (Day day : Day.values()) {
            sb.append(String.format("%-18s", day));
        }
        sb.append("\n");
        sb.append("-".repeat(102)).append("\n");
        for (int hour = 9; hour < 17; hour++) {
            sb.append(String.format("%-12s", String.format("%02d:00-%02d:00", hour, hour + 1)));
            for (Day day : Day.values()) {
                String cell = "-";
                for (Assignment assignment : list) {
                    if (assignment.covers(new TimeSlot(day, hour))) {
                        cell = assignment.getSession().getLabel() + " " + assignment.getRoom().getId();
                    }
                }
                sb.append(String.format("%-18s", cell));
            }
            sb.append("\n");
        }

        sb.append("-".repeat(102)).append("\n");
        for (Assignment assignment : list) {
            Session session = assignment.getSession();
            Course course = session.getCourse();
            int startHour = assignment.getStart().getHour();
            sb.append(String.format("%-10s %02d:00-%02d:00  %-10s %-30s %-20s %s%n",
                    assignment.getStart().getDay(), startHour, startHour + session.getHours(),
                    session.getLabel(), course.getTitle(), course.getInstructor().getName(),
                    assignment.getRoom().getId()));
        }
        sb.append(formatNotScheduled(yearGroup));
        return sb.toString();
    }

    // Formats the unscheduled sessions of the given year group in one line, or returns
    // an empty text if there are none.
    private String formatNotScheduled(int yearGroup) {
        StringBuilder sb = new StringBuilder();
        for (UnscheduledSession item : timetable.getUnscheduled()) {
            Session session = item.getSession();
            if (session.getCourse().getYearGroup() == yearGroup) {
                sb.append(session.getLabel()).append(" (").append(session.getHours()).append(" h), ");
            }
        }
        if (sb.isEmpty()) {
            return "";
        }
        return "\nNot scheduled for Year " + yearGroup + ": " + sb + "see option 5\n";
    }

    // Formats the list of all scheduled sessions sorted by day and start hour.
    public String formatAllAssignments() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ALL SCHEDULED SESSIONS ===\n");
        List<Assignment> list = getSortedAssignments();
        if (list.isEmpty()) {
            sb.append("No scheduled sessions.\n");
            return sb.toString();
        }
        sb.append(String.format("%-3s %-10s %-13s %-10s %-5s %-20s %s%n",
                "#", "Day", "Time", "Session", "Year", "Instructor", "Room"));
        int number = 1;
        for (Assignment assignment : list) {
            Session session = assignment.getSession();
            Course course = session.getCourse();
            int startHour = assignment.getStart().getHour();
            String time = String.format("%02d:00-%02d:00", startHour, startHour + session.getHours());
            sb.append(String.format("%-3d %-10s %-13s %-10s %-5d %-20s %s%n",
                    number++, assignment.getStart().getDay(), time, session.getLabel(),
                    course.getYearGroup(), course.getInstructor().getName(),
                    assignment.getRoom().getId()));
        }
        return sb.toString();
    }

    // Returns all scheduled sessions sorted by day, start hour and session label.
    private List<Assignment> getSortedAssignments() {
        List<Assignment> list = new ArrayList<>(timetable.getAssignments());
        list.sort(Comparator.comparing((Assignment a) -> a.getStart().getDay())
                .thenComparingInt(a -> a.getStart().getHour())
                .thenComparing(a -> a.getSession().getLabel()));
        return list;
    }

    // Formats all scheduled sessions as CSV, one session per line.
    public String formatAssignmentsCsv() {
        StringBuilder sb = new StringBuilder("day,start,end,session,title,year,instructor,room\n");
        for (Assignment assignment : getSortedAssignments()) {
            Session session = assignment.getSession();
            Course course = session.getCourse();
            int startHour = assignment.getStart().getHour();
            sb.append(String.format("%s,%02d:00,%02d:00,%s,%s,%d,%s,%s\n",
                    assignment.getStart().getDay(), startHour, startHour + session.getHours(),
                    session.getLabel(), csvField(course.getTitle()), course.getYearGroup(),
                    csvField(course.getInstructor().getName()), assignment.getRoom().getId()));
        }
        return sb.toString();
    }

    // Puts a CSV value in quotes if it contains a comma or a quote.
    private String csvField(String value) {
        if (value.contains(",") || value.contains("\"")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    // Formats the unscheduled sessions and soft-constraint warnings (Screen 5).
    public String formatUnscheduled(List<Violation> warnings) {
        StringBuilder sb = new StringBuilder();
        List<UnscheduledSession> items = timetable.getUnscheduled();

        sb.append("=== UNSCHEDULED SESSIONS ===\n");
        if (items.isEmpty()) {
            sb.append("No unscheduled sessions.\n");
        } else {
            sb.append(String.format("%-3s %-12s %-5s %-6s %-9s %-13s %s%n",
                    "#", "Session", "Year", "Hours", "Students", "Problem type", "Reason"));
            int number = 1;
            for (UnscheduledSession item : items) {
                Session session = item.getSession();
                sb.append(String.format("%-3d %-12s %-5d %-6d %-9d %-13s %s%n", number++, session.getLabel(),
                        session.getCourse().getYearGroup(), session.getHours(),
                        session.getCourse().getStudentCount(), item.getProblemType(), item.getReason()));
            }
            for (UnscheduledSession item : items) {
                String label = item.getSession().getLabel();
                if (item.getProblemType() == ProblemType.NO_ROOM) {
                    sb.append("\n").append(label)
                            .append(": no suitable room. Use option 7 to generate a classroom request email.");
                } else if (item.getProblemType() == ProblemType.CONSTRAINT) {
                    sb.append("\n").append(label)
                            .append(": blocked by a constraint. Please contact the coordinator to resolve it.");
                }
            }
            sb.append("\n");
        }

        sb.append("\n=== SOFT-CONSTRAINT WARNINGS ===\n");
        if (warnings.isEmpty()) {
            sb.append("No warnings.\n");
        } else {
            for (Violation warning : warnings) {
                sb.append("[WARN] ").append(warning.getRule().getCode())
                        .append(": ").append(warning.getMessage()).append("\n");
            }
        }
        return sb.toString();
    }

    // Formats a classroom request email draft for an unscheduled NO_ROOM session.
    public String formatEmail(UnscheduledSession item, TimeSlot suggested) {
        Session session = item.getSession();
        Course course = session.getCourse();
        String roomType = session.getType().getRoomType() == RoomType.LABORATORY ? "Laboratory" : "Classroom";
        String requestedTime = suggested != null
                ? String.format("%s, %02d:00-%02d:00", dayName(suggested.getDay()),
                        suggested.getHour(), suggested.getHour() + session.getHours())
                : "No conflict-free time slot available (to be determined)";

        StringBuilder sb = new StringBuilder();
        sb.append("=== CLASSROOM REQUEST EMAIL DRAFT ===\n\n");
        sb.append("To: Dean's Office / University Space Allocation Office\n");
        sb.append("Subject: Classroom Request for ").append(session.getLabel())
                .append(" (").append(course.getTitle()).append(")\n\n");
        sb.append("Dear Space Allocation Office,\n\n");
        sb.append("Our department needs an external room for the following course session that could not be scheduled with our current rooms:\n\n");
        sb.append("Course:          ").append(course.getCode()).append(" - ").append(course.getTitle())
                .append(" (").append(session.getLabel()).append(")\n");
        sb.append("Year Group:      Year ").append(course.getYearGroup()).append('\n');
        sb.append("Instructor:      ").append(course.getInstructor().getName()).append('\n');
        sb.append("Students:        ").append(course.getStudentCount()).append('\n');
        sb.append("Required Room:   ").append(roomType)
                .append(" (capacity >= ").append(course.getStudentCount()).append(")\n");
        sb.append("Duration:        ").append(session.getHours()).append(session.getHours() == 1 ? " hour\n" : " hours\n");
        sb.append("Requested Time:  ").append(requestedTime).append('\n');
        sb.append("Reason:          ").append(item.getReason()).append("\n\n");
        sb.append("Could you please let us know if a suitable ").append(roomType)
                .append(" is available at the requested time?\n\n");
        sb.append("Best regards,\n");
        sb.append("Department Course Timetable Coordinator\n");
        return sb.toString();
    }

    // Returns the full English name of a working day.
    private String dayName(Day day) {
        return switch (day) {
            case MONDAY -> "Monday";
            case TUESDAY -> "Tuesday";
            case WEDNESDAY -> "Wednesday";
            case THURSDAY -> "Thursday";
            case FRIDAY -> "Friday";
        };
    }

    // Saves the given text to a file inside the output folder, creating the folder if needed
    // and replacing an older file; returns false if the file cannot be written.
    public boolean saveToFile(String text, String fileName) {
        try {
            Files.createDirectories(Path.of(outputFolder));
            Files.writeString(Path.of(outputFolder, fileName), text.replace("\r\n", "\n"));
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
