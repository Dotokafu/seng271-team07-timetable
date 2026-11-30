import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// Console menu interface for interacting with the timetable management system.
public class ConsoleUI {
    private final Scanner scanner;
    private final Department department;
    private final Timetable timetable;
    private final Scheduler scheduler;
    private final ConstraintChecker checker;
    private final OutputWriter output;

    public ConsoleUI() {
        this.scanner = new Scanner(System.in);
        this.department = new Department();
        this.timetable = new Timetable();
        this.checker = new ConstraintChecker(department, timetable);
        this.scheduler = new Scheduler(department, timetable, checker);
        this.output = new OutputWriter(timetable, "output");
    }

    public ConsoleUI(Department department, Timetable timetable, Scheduler scheduler,
            ConstraintChecker checker, OutputWriter output) {
        this.scanner = new Scanner(System.in);
        this.department = department;
        this.timetable = timetable;
        this.scheduler = scheduler;
        this.checker = checker;
        this.output = output;
    }

    public void start() {
        int choice = -1;
        while (choice != 0) {
            printMenu();
            choice = readInt("Select an option: ", 0, 8);
            if (choice == -1) {
                continue;
            }

            switch (choice) {
                case 1 -> loadData();
                case 2 -> generateTimetable();
                case 3 -> viewYearTimetable();
                case 4 -> viewAllAssignments();
                case 5 -> viewUnscheduled();
                case 6 -> modifyOrRemove();
                case 7 -> generateClassroomRequest();
                case 8 -> saveTimetable();
                case 0 -> System.out.println("Goodbye.");
                default -> System.out.println("Unknown option: " + choice);
            }
        }
    }

    private void printMenu() {
        System.out.println("==================================================");
        System.out.println(" DEPARTMENT COURSE TIMETABLE MANAGEMENT SYSTEM");
        System.out.println("==================================================");
        System.out.println(" 1. Load input data");
        System.out.println(" 2. Generate timetable automatically");
        System.out.println(" 3. View weekly timetable by year group");
        System.out.println(" 4. View all scheduled sessions");
        System.out.println(" 5. View unscheduled sessions and warnings");
        System.out.println(" 6. Modify or remove an assignment");
        System.out.println(" 7. Generate classroom request email");
        System.out.println(" 8. Save timetable and reports to files");
        System.out.println(" 0. Exit");
    }

    // Loads the four input files and shows the result as in Screen 2; returns to the menu if a file is missing.
    private void loadData() {
        String roomsFile = "data/rooms.csv";
        String instructorsFile = "data/instructors.txt";
        String coursesFile = "data/courses.csv";
        String requestsFile = "data/constraints.txt";

        System.out.println();
        System.out.println("=== LOAD INPUT DATA ===");

        boolean missing = false;
        for (String path : new String[] { roomsFile, instructorsFile, coursesFile, requestsFile }) {
            if (!new File(path).exists()) {
                System.out.println("Error: " + path + " not found.");
                missing = true;
            }
        }
        if (missing) {
            System.out.println("No data was loaded. Returning to the main menu.");
            System.out.println();
            return;
        }

        department.clear();
        timetable.clear();

        RoomReader roomReader = new RoomReader(roomsFile);
        InstructorReader instructorReader = new InstructorReader(instructorsFile);
        CourseReader courseReader = new CourseReader(coursesFile);
        RequestReader requestReader = new RequestReader(requestsFile);

        List<InputReader> readers = List.of(roomReader, instructorReader, courseReader, requestReader);
        List<String> warnings = new ArrayList<>();
        for (InputReader reader : readers) {
            reader.read(department);
            warnings.addAll(reader.getWarnings());
        }

        int mandatory = requestReader.getMandatoryCount();
        int preferred = requestReader.getPreferredCount();
        printLoaded(roomsFile, department.getRooms().size() + " rooms loaded");
        printLoaded(instructorsFile, department.getInstructors().size() + " instructors loaded");
        printLoaded(coursesFile, department.getCourses().size() + " courses loaded");
        printLoaded(requestsFile, (mandatory + preferred) + " requests loaded ("
                + mandatory + " mandatory, " + preferred + " preferred)");

        if (!warnings.isEmpty()) {
            System.out.println();
            System.out.println("WARNINGS:");
            for (String warning : warnings) {
                System.out.println("   " + warning);
            }
        }

        System.out.println();
        System.out.println("Data loaded with " + warnings.size() + (warnings.size() == 1 ? " warning." : " warnings."));
        waitForEnter();
    }

    // Prints one "Reading <file> ..... <result>" line of the load screen.
    private void printLoaded(String path, String result) {
        StringBuilder line = new StringBuilder("Reading " + path + " ");
        while (line.length() < 33) {
            line.append('.');
        }
        System.out.println(line + " " + result);
    }

    // Waits until the user presses Enter before the menu is shown again.
    private void waitForEnter() {
        System.out.print("Press Enter to return to the main menu...");
        if (scanner.hasNextLine()) {
            scanner.nextLine();
        }
        System.out.println();
    }

    // Runs the automatic scheduler and displays the generation report (Screen 3).
    private void generateTimetable() {
        if (department.getCourses().isEmpty()) {
            System.out.println("\nNo input data loaded. Please load input data first (option 1).");
            waitForEnter();
            return;
        }

        List<SchedulingResult> results = scheduler.generate();
        System.out.println();
        System.out.print(output.formatGenerationReport(results));
        System.out.println();
        waitForEnter();
    }

    // Returns true if a timetable has been generated.
    private boolean isGenerated() {
        return !timetable.getAssignments().isEmpty() || !timetable.getUnscheduled().isEmpty();
    }

    // Displays the weekly timetable for a selected year group (1-4).
    private void viewYearTimetable() {
        if (!isGenerated()) {
            System.out.println("\nGenerate the timetable first (option 2).");
            waitForEnter();
            return;
        }
        int year = readInt("Enter year group (1-4): ", 1, 4);
        if (year == -1) {
            return;
        }
        System.out.println();
        System.out.println(output.formatYearTimetable(year));
        waitForEnter();
    }

    // Displays all scheduled sessions;
    // to be implemented in a later version.
    private void viewAllAssignments() {
        System.out.println("View all scheduled sessions: not implemented yet.");
    }

    // Displays unscheduled sessions and soft-constraint warnings (Screen 5).
    private void viewUnscheduled() {
        if (!isGenerated()) {
            System.out.println("\nGenerate the timetable first (option 2).");
            waitForEnter();
            return;
        }
        List<Violation> warnings = checker.checkAllSoft();
        System.out.println();
        System.out.println(output.formatUnscheduled(warnings));
        waitForEnter();
    }

    // Allows the coordinator to move or remove a scheduled session;
    // to be implemented in a later version.
    private void modifyOrRemove() {
        System.out.println("Modify or remove an assignment: not implemented yet.");
    }

    // Generates and saves a classroom request email draft for a NO_ROOM session;
    // to be implemented in a later version.
    private void generateClassroomRequest() {
        System.out.println("Generate classroom request email: not implemented yet.");
    }

    // Saves timetables and reports to the output folder;
    // to be implemented in a later version.
    private void saveTimetable() {
        System.out.println("Save timetable and reports: not implemented yet.");
    }

    // Reads an integer within [min, max]; returns -1 if it is invalid and 0 (exit) if the input has ended.
    private int readInt(String prompt, int min, int max) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            System.out.println();
            return 0;
        }
        String line = scanner.nextLine().trim();
        try {
            int value = Integer.parseInt(line);
            if (value < min || value > max) {
                System.out.println("Please enter a number between " + min + " and " + max + ".");
                return -1;
            }
            return value;
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number from the menu.");
            return -1;
        }
    }
}
