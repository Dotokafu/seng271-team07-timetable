import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// Base class for reading an input file and collecting warnings for invalid lines.
public abstract class InputReader {
    private final String filePath;
    private final List<String> warnings;

    public InputReader(String filePath) {
        this.filePath = filePath;
        this.warnings = new ArrayList<>();
    }

    public String getFilePath() {
        return filePath;
    }

    public List<String> getWarnings() {
        return warnings;
    }

    public abstract void read(Department department);

    // Reads all lines of the file; empty and comment (#) lines are kept as "" so line numbers stay correct.
    protected List<String> readLines() {
        List<String> lines = new ArrayList<>();
        File file = new File(filePath);

        if (!file.exists()) {
            addWarning(0, "file not found (" + filePath + ")");
            return lines;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("#")) {
                    line = "";
                }
                lines.add(line);
            }
        } catch (IOException e) {
            addWarning(0, "error reading file (" + e.getMessage() + ")");
        }

        return lines;
    }

    // Splits a line by the separator, trims every field and checks the field count.
    protected String[] splitLine(String line, String separator, int fieldCount, int lineNo) {
        if (line == null) {
            addWarning(lineNo, "line is null");
            return null;
        }

        String[] rawTokens = line.split(java.util.regex.Pattern.quote(separator), -1);
        String[] tokens = new String[rawTokens.length];

        for (int i = 0; i < rawTokens.length; i++) {
            tokens[i] = rawTokens[i].trim();
        }

        if (tokens.length != fieldCount) {
            addWarning(lineNo, "expected " + fieldCount + " fields but found " + tokens.length);
            return null;
        }

        return tokens;
    }

    // Parses a whole number of 0 or more; returns -1 with a warning if it is missing, not a number or negative.
    protected int parseNumber(String value, String fieldName, int lineNo) {
        if (value == null || value.isEmpty()) {
            addWarning(lineNo, "missing value for " + fieldName);
            return -1;
        }

        int number;
        try {
            number = Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            addWarning(lineNo, "invalid value \"" + value + "\" for " + fieldName);
            return -1;
        }

        if (number < 0) {
            addWarning(lineNo, "invalid value \"" + value + "\" for " + fieldName + " (must be 0 or more)");
            return -1;
        }

        return number;
    }

    // Adds a warning with the file name and, for a record, its line number.
    protected void addWarning(int lineNo, String message) {
        String fileName = new File(filePath).getName();
        if (lineNo > 0) {
            warnings.add(fileName + ", line " + lineNo + ": " + message + " -> record skipped");
        } else {
            warnings.add(fileName + ": " + message + " -> file skipped");
        }
    }

    // Parses slot expressions like "MONDAY:09-12|WEDNESDAY:13-15" or "None"; returns null if the format is invalid.
    protected List<TimeSlot> parseSlots(String text, int lineNo) {
        List<TimeSlot> slots = new ArrayList<>();
        if (text == null || text.isEmpty() || text.equalsIgnoreCase("None")) {
            return slots;
        }

        String[] ranges = text.split("\\|");
        for (String range : ranges) {
            range = range.trim();
            if (range.isEmpty()) {
                continue;
            }

            String[] parts = range.split(":");
            if (parts.length != 2) {
                addWarning(lineNo, "invalid slot format \"" + range + "\"");
                return null;
            }

            Day day;
            try {
                day = Day.valueOf(parts[0].trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                addWarning(lineNo, "invalid day \"" + parts[0] + "\" in slot definition");
                return null;
            }

            String[] hours = parts[1].split("-");
            if (hours.length != 2) {
                addWarning(lineNo, "invalid hour range \"" + parts[1] + "\"");
                return null;
            }

            try {
                int startHour = Integer.parseInt(hours[0].trim());
                int endHour = Integer.parseInt(hours[1].trim());

                if (startHour < 9 || endHour > 17 || startHour >= endHour) {
                    addWarning(lineNo, "slot hours out of range (09-17) in \"" + range + "\"");
                    return null;
                }

                for (int h = startHour; h < endHour; h++) {
                    slots.add(new TimeSlot(day, h));
                }
            } catch (NumberFormatException e) {
                addWarning(lineNo, "non-numeric hour in slot definition \"" + range + "\"");
                return null;
            }
        }

        return slots;
    }
}
