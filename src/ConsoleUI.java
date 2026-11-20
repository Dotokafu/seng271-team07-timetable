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
                // Invalid input message already printed by readInt; do not run switch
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

    // Loads courses, instructors, rooms and special requests from the data folder;
    // Clears existing data first to prevent duplicate entries on repeated loads.
    private void loadData() {
        System.out.println("\nLoading input data...");
        department.clear();
        timetable.clear();

        List<InputReader> readers = new ArrayList<>();
        readers.add(new RoomReader("data/rooms.csv"));
        readers.add(new InstructorReader("data/instructors.txt"));
        readers.add(new CourseReader("data/courses.csv"));
        readers.add(new RequestReader("data/constraints.txt"));

        List<String> allWarnings = new ArrayList<>();

        for (InputReader reader : readers) {
            reader.read(department);
            allWarnings.addAll(reader.getWarnings());
        }

        // Print warnings if any were produced
        if (!allWarnings.isEmpty()) {
            System.out.println("\nWarnings encountered during loading:");
            for (String warning : allWarnings) {
                System.out.println("  " + warning);
            }
        }

        System.out.println("\nData loading completed:");
        System.out.println("  Rooms: " + department.getRooms().size());
        System.out.println("  Instructors: " + department.getInstructors().size());
        System.out.println("  Courses: " + department.getCourses().size());
        System.out.println("  Special Requests: " + department.getRequests().size());
        System.out.println();
    }

    // Runs the automatic scheduler and displays the generation summary;
    // to be implemented in a later version.
    private void generateTimetable() {
        System.out.println("Generate timetable: not implemented yet.");
    }

    // Displays the weekly timetable for a selected year group (1-4);
    // to be implemented in a later version.
    private void viewYearTimetable() {
        System.out.println("View weekly timetable by year group: not implemented yet.");
    }

    // Displays all scheduled sessions;
    // to be implemented in a later version.
    private void viewAllAssignments() {
        System.out.println("View all scheduled sessions: not implemented yet.");
    }

    // Displays unscheduled sessions and soft-constraint warnings;
    // to be implemented in a later version.
    private void viewUnscheduled() {
        System.out.println("View unscheduled sessions and warnings: not implemented yet.");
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

    // Reads an integer from the user within [min, max];
    // returns -1 if the input is not a valid number in range.
    private int readInt(String prompt, int min, int max) {
        System.out.print(prompt);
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
