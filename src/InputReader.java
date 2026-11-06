import java.util.List;
import java.util.ArrayList;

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

    // Reads all lines from the file;
    // returns null for now, to be implemented in a later version.
    protected List<String> readLines() {
        return null;
    }

    // Splits a line by the separator and checks the field count;
    // returns null for now, to be implemented in a later version.
    protected String[] splitLine(String line, String separator, int fieldCount, int lineNo) {
        return null;
    }

    // Parses an integer field and records a warning if it is not a valid number;
    // returns -1 for now, to be implemented in a later version.
    protected int parseNumber(String value, String fieldName, int lineNo) {
        return -1;
    }

    protected void addWarning(int lineNo, String message) {
        warnings.add("Line " + lineNo + ": " + message);
    }
}
