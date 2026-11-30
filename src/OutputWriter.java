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
        List<SchedulingResult> safeResults = (results != null) ? results : List.of();
        StringBuilder sb = new StringBuilder();
        sb.append("=== AUTOMATIC TIMETABLE GENERATION ===\n");

        sb.append("Step 1/2: Processing fixed-time requests...\n");
        int fixedCount = 0;
        for (SchedulingResult result : safeResults) {
            if (result.isFixed()) {
                sb.append(formatResultLine(result)).append('\n');
                fixedCount++;
            }
        }
        if (fixedCount == 0) {
            sb.append("  (none)\n");
        }

        sb.append("Step 2/2: Scheduling remaining sessions...\n");
        int remainingCount = 0;
        for (SchedulingResult result : safeResults) {
            if (!result.isFixed()) {
                sb.append(formatResultLine(result)).append('\n');
                remainingCount++;
            }
        }
        if (remainingCount == 0) {
            sb.append("  (none)\n");
        }

        int scheduled = 0;
        for (SchedulingResult result : safeResults) {
            if (result.isPlaced()) {
                scheduled++;
            }
        }
        int total = safeResults.size();
        int unscheduled = total - scheduled;
        int warnings = 0;

        sb.append("--------------------------------------------------\n");
        sb.append("SUMMARY: Total sessions: ").append(total)
                .append(" | Scheduled: ").append(scheduled)
                .append(" | Unscheduled: ").append(unscheduled)
                .append(" | Warnings: ").append(warnings).append('\n');
        sb.append("--------------------------------------------------\n");
        return sb.toString();
    }

    // Formats a fallback generation summary directly from the Timetable state.
    public String formatGenerationReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== AUTOMATIC TIMETABLE GENERATION ===\n");
        for (Assignment assignment : timetable.getAssignments()) {
            sb.append(formatPlacedLine(assignment, 0, null)).append('\n');
        }
        for (UnscheduledSession problem : timetable.getUnscheduled()) {
            sb.append(formatFailedLine(problem.getSession(), problem)).append('\n');
        }
        int scheduled = timetable.getAssignments().size();
        int unscheduled = timetable.getUnscheduled().size();
        int total = scheduled + unscheduled;
        sb.append("--------------------------------------------------\n");
        sb.append("SUMMARY: Total sessions: ").append(total)
                .append(" | Scheduled: ").append(scheduled)
                .append(" | Unscheduled: ").append(unscheduled)
                .append(" | Warnings: 0\n");
        sb.append("--------------------------------------------------\n");
        return sb.toString();
    }

    // Formats one placed or unscheduled SchedulingResult line.
    private String formatResultLine(SchedulingResult result) {
        if (result.isPlaced()) {
            return formatPlacedLine(result.getAssignment(), result.getRejectedAttempts(), result.getNote());
        }
        return formatFailedLine(result.getSession(), result.getProblem());
    }

    // Formats a successfully placed session line with optional note or rejected attempt count.
    private String formatPlacedLine(Assignment assignment, int rejectedAttempts, String note) {
        Session session = assignment.getSession();
        String label = session.getLabel();
        String day = shortDay(assignment.getStart().getDay());
        int startHour = assignment.getStart().getHour();
        int endHour = startHour + session.getHours();
        String time = String.format("%s %02d:00-%02d:00", day, startHour, endHour);
        String roomId = assignment.getRoom().getId();

        StringBuilder line = new StringBuilder(
                String.format("[OK]   %-10s %-16s %-5s", label, time, roomId).stripTrailing()
        );
        if (note != null && !note.isEmpty()) {
            line.append("  (").append(note).append(')');
        } else if (rejectedAttempts > 0) {
            line.append("  (after ").append(rejectedAttempts)
                    .append(rejectedAttempts == 1 ? " rejected attempt)" : " rejected attempts)");
        }
        return line.toString();
    }

    // Formats an unscheduled session failure line with its reason and problem type tag.
    private String formatFailedLine(Session session, UnscheduledSession problem) {
        String label = (session != null) ? session.getLabel() : "unknown";
        String reason = (problem != null) ? problem.getReason() : "Could not be scheduled";
        String tag = (problem != null && problem.getProblemType() != null)
                ? " [" + problem.getProblemType() + "]"
                : "";
        return String.format("[FAIL] %-10s %s%s", label, reason, tag);
    }

    // Returns the 3-letter abbreviation of a working day.
    private String shortDay(Day day) {
        if (day == null) {
            return "";
        }
        return switch (day) {
            case MONDAY -> "Mon";
            case TUESDAY -> "Tue";
            case WEDNESDAY -> "Wed";
            case THURSDAY -> "Thu";
            case FRIDAY -> "Fri";
        };
    }

    // Formats the weekly timetable of the given year group: a day/hour grid, then the
    // course code and title, instructor and room of every session.
    public String formatYearTimetable(int yearGroup) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== WEEKLY TIMETABLE - YEAR ").append(yearGroup).append(" ===\n");
        List<Assignment> list = timetable.getAssignmentsForYear(yearGroup);
        if (list.isEmpty()) {
            sb.append("No sessions scheduled for this year group.\n");
            return sb.toString();
        }

        sb.append(String.format("%-12s", "Time"));
        for (Day day : Day.values()) {
            sb.append(String.format("%-18s", day));
        }
        sb.append("\n");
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

        sb.append("\n");
        for (Assignment assignment : list) {
            Session session = assignment.getSession();
            Course course = session.getCourse();
            int startHour = assignment.getStart().getHour();
            sb.append(String.format("%-10s %02d:00-%02d:00  %-10s %-24s %-20s %s%n",
                    assignment.getStart().getDay(), startHour, startHour + session.getHours(),
                    session.getLabel(), course.getTitle(), course.getInstructor().getName(),
                    assignment.getRoom().getId()));
        }
        return sb.toString();
    }

    // Formats the list of all scheduled sessions;
    // returns null for now, to be implemented in a later version.
    public String formatAllAssignments() {
        return null;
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
                sb.append("[WARN] ").append(warning.getRule().getCode()).append(": ").append(warning.getMessage()).append("\n");
            }
        }
        return sb.toString();
    }

    // Formats a classroom request email draft for an unscheduled NO_ROOM session;
    // returns null for now, to be implemented in a later version.
    public String formatEmail(UnscheduledSession item, TimeSlot suggested) {
        return null;
    }

    // Saves the given text to a file inside the output folder;
    // returns false for now, to be implemented in a later version.
    public boolean saveToFile(String text, String fileName) {
        return false;
    }
}
