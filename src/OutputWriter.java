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

    // Formats a summary of the timetable generation results;
    // returns null for now, to be implemented in a later version.
    public String formatGenerationReport() {
        return null;
    }

    // Formats the weekly timetable of the given year group;
    // returns null for now, to be implemented in a later version.
    public String formatYearTimetable(int yearGroup) {
        return null;
    }

    // Formats the list of all scheduled sessions;
    // returns null for now, to be implemented in a later version.
    public String formatAllAssignments() {
        return null;
    }

    // Formats the unscheduled sessions and soft-constraint warnings;
    // returns null for now, to be implemented in a later version.
    public String formatUnscheduled(List<Violation> warnings) {
        return null;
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
