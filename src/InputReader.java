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

    // Parses slot expressions like "MONDAY:09-12|WEDNESDAY:13-15" or "None";
    // returns null if the format is invalid.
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
                if (!line.isEmpty() && !line.startsWith("#")) {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            addWarning(0, "error reading file (" + e.getMessage() + ")");
        }

        return lines;
    }

    // Splits a line by the separator, trims whitespace from all fields,
    // and verifies that the field count matches fieldCount.
    protected String[] splitLine(String line, String separator, int fieldCount, int lineNo) {
        if (line == null) {
            addWarning(lineNo, "line is null");
            return null;
        }

        // Use limit -1 to preserve trailing empty tokens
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

    // Parses an integer field and records a warning if it is not a valid number.
    // Returns -1 on failure.
    protected int parseNumber(String value, String fieldName, int lineNo) {
        if (value == null || value.isEmpty()) {
            addWarning(lineNo, "missing value for " + fieldName);
            return -1;
        }

        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            addWarning(lineNo, "invalid value \"" + value + "\" for " + fieldName);
            return -1;
        }
    }

    // Adds a formatted warning following Karar 1 standard:
    // "filename, line X: message -> record skipped"
    protected void addWarning(int lineNo, String message) {
        String fileName = new File(filePath).getName();
        if (lineNo > 0) {
            warnings.add(fileName + ", line " + lineNo + ": " + message + " -> record skipped");
        } else {
            warnings.add(fileName + ": " + message + " -> operation aborted");
        }
    }

    // Parses slot expressions like "MONDAY:09-12|WEDNESDAY:13-15" or "None";
    // returns null if the format is invalid.
    protected List<TimeSlot> parseSlots(String text, int lineNo) {
        List<TimeSlot> slots = new ArrayList<>();
        if (text == null || text.isEmpty() || text.equalsIgnoreCase("None")) {
            return slots;
        }

        // Multiple ranges are separated by '|' as per SRS v2
        String[] ranges = text.split("\\|");
        for (String range : ranges) {
            range = range.trim();
            if (range.isEmpty())
                continue;

            // Format: DAY:START-END (e.g. FRIDAY:09-12)
            String[] parts = range.split(":");
            if (parts.length != 2) {
                addWarning(lineNo, "invalid slot format \"" + range + "\"");
                return null;
            }

            String dayStr = parts[0].trim().toUpperCase();
            Day day;
            try {
                day = Day.valueOf(dayStr);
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
