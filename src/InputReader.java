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

    // Reads all lines from the file, skipping empty lines and comments (#).
    // Does not terminate unexpectedly if the file is missing or unreadable.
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
}
