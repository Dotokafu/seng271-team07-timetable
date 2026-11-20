import java.util.List;

// Reads course records from courses.csv and adds valid courses to the department.
public class CourseReader extends InputReader {

    public CourseReader(String filePath) {
        super(filePath);
    }

    // Reads and validates course lines; invalid lines are skipped with a warning.
    @Override
    public void read(Department department) {
        List<String> lines = readLines();
        int lineNo = 0;

        for (String line : lines) {
            lineNo++;

            // Fields: code, title, year, instructorId, theoryHours, labHours, students
            String[] fields = splitLine(line, ",", 7, lineNo);
            if (fields == null) {
                continue;
            }

            String code = fields[0];
            String title = fields[1];

            // Skip the header line
            if (lineNo == 1 && code.equalsIgnoreCase("code")) {
                continue;
            }

            if (code.isEmpty() || title.isEmpty()) {
                addWarning(lineNo, "course code and title cannot be empty");
                continue;
            }

            if (department.findCourse(code) != null) {
                addWarning(lineNo, "duplicate course code \"" + code + "\"");
                continue;
            }

            int year = parseNumber(fields[2], "year", lineNo);
            if (year == -1) {
                continue;
            }
            if (year < 1 || year > 4) {
                addWarning(lineNo, "year must be between 1 and 4");
                continue;
            }

            Instructor instructor = department.findInstructor(fields[3]);
            if (instructor == null) {
                addWarning(lineNo, "instructor \"" + fields[3] + "\" not found");
                continue;
            }

            int theoryHours = parseNumber(fields[4], "theory hours", lineNo);
            if (theoryHours == -1) {
                continue;
            }

            int labHours = parseNumber(fields[5], "lab hours", lineNo);
            if (labHours == -1) {
                continue;
            }

            int students = parseNumber(fields[6], "students", lineNo);
            if (students == -1) {
                continue;
            }

            if (theoryHours < 0 || labHours < 0 || theoryHours + labHours == 0) {
                addWarning(lineNo, "hours must be 0 or more, and theory + lab must be greater than 0");
                continue;
            }

            if (students <= 0) {
                addWarning(lineNo, "students must be greater than 0");
                continue;
            }

            Course course = new Course(code, title, year, instructor, theoryHours, labHours, students);
            course.createSessions();
            instructor.addCourse(course);
            department.addCourse(course);
        }
    }
}
