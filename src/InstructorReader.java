import java.util.List;

// Reads instructor records from instructors.txt and adds valid instructors to the department.
public class InstructorReader extends InputReader {

    public InstructorReader(String filePath) {
        super(filePath);
    }

    // Reads and validates instructor lines; invalid lines are skipped with a warning.
    @Override
    public void read(Department department) {
        List<String> lines = readLines();
        int lineNo = 0;

        for (String line : lines) {
            lineNo++;

            // Fields: instructorId; name; unavailableSlots; preferredSlots
            String[] fields = splitLine(line, ";", 4, lineNo);
            if (fields == null) {
                continue;
            }

            String id = fields[0];
            String name = fields[1];

            // Skip the header line
            if (lineNo == 1 && id.equalsIgnoreCase("instructorId")) {
                continue;
            }

            if (id.isEmpty() || name.isEmpty()) {
                addWarning(lineNo, "instructor ID and name cannot be empty");
                continue;
            }

            if (department.findInstructor(id) != null) {
                addWarning(lineNo, "duplicate instructor ID \"" + id + "\"");
                continue;
            }

            List<TimeSlot> unavailableSlots = parseSlots(fields[2], lineNo);
            if (unavailableSlots == null) {
                continue;
            }

            List<TimeSlot> preferredSlots = parseSlots(fields[3], lineNo);
            if (preferredSlots == null) {
                continue;
            }

            Instructor instructor = new Instructor(id, name, unavailableSlots, preferredSlots);
            department.addInstructor(instructor);
        }
    }
}
