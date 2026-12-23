import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

// Console menu interface for interacting with the timetable management system.
public class ConsoleUI {
    private final Scanner scanner;
    private final Department department;
    private final Timetable timetable;
    private final Scheduler scheduler;
    private final ConstraintChecker checker;
    private final OutputWriter output;
    private boolean manualChanges;

    public ConsoleUI() {
        this.scanner = new Scanner(System.in);
        this.department = new Department();
        this.timetable = new Timetable();
        this.checker = new ConstraintChecker(department, timetable);
        this.scheduler = new Scheduler(department, timetable, checker);
        this.output = new OutputWriter(timetable, "output");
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
        System.out.println();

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

        if (!confirmLosingChanges()) {
            return;
        }
        department.clear();
        timetable.clear();
        manualChanges = false;

        RoomReader roomReader = new RoomReader(roomsFile);
        InstructorReader instructorReader = new InstructorReader(instructorsFile);
        CourseReader courseReader = new CourseReader(coursesFile);
        RequestReader requestReader = new RequestReader(requestsFile);

        List<InputReader> readers = List.of(roomReader, instructorReader, courseReader, requestReader);
        int warningCount = 0;
        for (InputReader reader : readers) {
            reader.read(department);
            warningCount += reader.getWarnings().size();
        }

        int mandatory = requestReader.getMandatoryCount();
        int preferred = requestReader.getPreferredCount();
        printLoaded(roomsFile, department.getRooms().size() + " rooms loaded");
        printLoaded(instructorsFile, department.getInstructors().size() + " instructors loaded");
        printLoaded(coursesFile, department.getCourses().size() + " courses loaded");
        printLoaded(requestsFile, (mandatory + preferred) + " requests loaded ("
                + mandatory + " mandatory, " + preferred + " preferred)");

        System.out.println();
        if (warningCount == 0) {
            System.out.println("Data loaded with 0 warnings.");
        } else {
            System.out.println("WARNINGS (" + warningCount + "): invalid records were skipped");
            System.out.println();
            for (InputReader reader : readers) {
                printWarnings(reader);
            }
        }
        System.out.println();
        waitForEnter();
    }

    // Prints the file name and warnings of one reader, if it has any.
    private void printWarnings(InputReader reader) {
        if (reader.getWarnings().isEmpty()) {
            return;
        }
        System.out.println(new File(reader.getFilePath()).getName());
        for (String warning : reader.getWarnings()) {
            System.out.println("   " + warning);
        }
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

        if (!confirmLosingChanges()) {
            return;
        }
        List<SchedulingResult> results = scheduler.generate();
        manualChanges = false;
        System.out.println();
        System.out.print(output.formatGenerationReport(results));
        System.out.println();
        waitForEnter();
    }

    // Returns true if there are no manual changes or the user accepts losing them.
    private boolean confirmLosingChanges() {
        if (!manualChanges || readYesNo("Manual changes will be lost. Continue? (y/n): ")) {
            return true;
        }
        System.out.println("Cancelled. The current timetable is kept.\n");
        waitForEnter();
        return false;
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

    // Displays all scheduled sessions.
    private void viewAllAssignments() {
        if (!isGenerated()) {
            System.out.println("\nGenerate the timetable first (option 2).");
            waitForEnter();
            return;
        }
        System.out.println();
        System.out.println(output.formatAllAssignments());
        waitForEnter();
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

    // Allows the coordinator to move or remove a scheduled session (Screen 6).
    private void modifyOrRemove() {
        if (!isGenerated()) {
            System.out.println("\nGenerate the timetable first (option 2).");
            waitForEnter();
            return;
        }
        System.out.println("\n=== MODIFY OR REMOVE AN ASSIGNMENT ===");
        System.out.println("Leave an answer blank to cancel.\n");

        Session session = readSession();
        if (session == null) {
            System.out.println("Cancelled. No change was made.");
        } else if (timetable.findAssignment(session) == null) {
            System.out.println(session.getLabel() + " is not scheduled, so it cannot be modified (see option 5).");
        } else {
            System.out.println("Current assignment: " + output.formatAssignment(timetable.findAssignment(session)));
            System.out.println("\n1. Move   2. Remove   0. Cancel");
            int action = -1;
            while (action == -1) {
                action = readInt("Select an option: ", 0, 2);
            }
            System.out.println();
            switch (action) {
                case 1 -> moveSession(session);
                case 2 -> removeSession(session);
                case 0 -> System.out.println("Cancelled. No change was made.");
            }
        }
        System.out.println();
        waitForEnter();
    }

    // Asks for a new day, hour and room until the session is moved or the user stops.
    private void moveSession(Session session) {
        boolean tryAgain = true;
        while (tryAgain) {
            Day day = readDay();
            int hour = day == null ? -1 : readHour();
            Room room = hour == -1 ? null : readRoom();
            if (room == null) {
                System.out.println("Cancelled. No change was made.");
                return;
            }
            tryAgain = !applyMove(session, new TimeSlot(day, hour), room)
                    && readYesNo("Try another option? (y/n): ");
            if (tryAgain) {
                System.out.println();
            }
        }
    }

    // Moves the session if no hard constraint is broken and the user accepts the soft-constraint
    // warnings; returns false if the session is not moved.
    private boolean applyMove(Session session, TimeSlot start, Room room) {
        System.out.println("\nChecking hard constraints...");
        List<Violation> violations = checker.checkMove(session, start, room);
        if (!violations.isEmpty()) {
            for (Violation violation : violations) {
                System.out.println("   [X] " + violation);
            }
            System.out.println("Modification REJECTED. The current assignment is kept.");
            return false;
        }
        System.out.println("   [OK] All hard constraints satisfied.");
        List<Violation> warnings = checker.checkSoft(session, start);
        for (Violation warning : warnings) {
            System.out.println("   [WARN] " + warning.getRule().getCode() + ": " + warning.getMessage());
        }
        if (!warnings.isEmpty() && !readYesNo("Apply the change anyway? (y/n): ")) {
            System.out.println("The current assignment is kept.");
            return false;
        }
        timetable.move(session, start, room);
        manualChanges = true;
        System.out.println("Assignment updated: " + output.formatAssignment(timetable.findAssignment(session)));
        return true;
    }

    // Removes the session from the timetable after a confirmation.
    private void removeSession(Session session) {
        if (readYesNo("Remove " + session.getLabel() + " from the timetable? (y/n): ")) {
            timetable.remove(session);
            manualChanges = true;
            System.out.println(session.getLabel() + " was removed. It is now listed under option 5.");
        } else {
            System.out.println("Cancelled. No change was made.");
        }
    }

    // Generates and saves a classroom request email draft for a selected NO ROOM session (Screen 7).
    private void generateClassroomRequest() {
        if (!isGenerated()) {
            System.out.println("\nGenerate the timetable first (option 2).");
            waitForEnter();
            return;
        }
        List<UnscheduledSession> noRoomItems = new ArrayList<>();
        for (UnscheduledSession item : timetable.getUnscheduled()) {
            if (item.getProblemType() == ProblemType.NO_ROOM) {
                noRoomItems.add(item);
            }
        }
        System.out.println("\n=== GENERATE CLASSROOM REQUEST EMAIL ===");
        if (noRoomItems.isEmpty()) {
            System.out.println("There are no NO ROOM unscheduled sessions.\n");
            waitForEnter();
            return;
        }
        for (int i = 0; i < noRoomItems.size(); i++) {
            UnscheduledSession item = noRoomItems.get(i);
            Session session = item.getSession();
            System.out.printf(" %d. %s (%d students, %d h) - %s%n",
                    i + 1, session.getLabel(), session.getCourse().getStudentCount(),
                    session.getHours(), item.getReason());
        }
        System.out.println(" 0. Cancel");
        int choice = -1;
        while (choice == -1) {
            choice = readInt("Select a session (0 to cancel): ", 0, noRoomItems.size());
        }
        if (choice == 0) {
            System.out.println("Cancelled.\n");
            waitForEnter();
            return;
        }
        UnscheduledSession selected = noRoomItems.get(choice - 1);
        Session session = selected.getSession();
        TimeSlot suggested = scheduler.suggestSlot(session);
        String email = output.formatEmail(selected, suggested);
        System.out.println("\n=== EMAIL DRAFT ===\n");
        System.out.println(email);
        if (readYesNo("Save this email to a file? (y/n): ")) {
            saveFile(email, "classroom_request_" + session.getLabel() + ".txt");
        } else {
            System.out.println("The email was not saved.");
        }
        System.out.println();
        waitForEnter();
    }

    // Saves the year timetables, the list of scheduled sessions and the unscheduled report
    // to the output folder.
    private void saveTimetable() {
        if (!isGenerated()) {
            System.out.println("\nGenerate the timetable first (option 2).");
            waitForEnter();
            return;
        }
        System.out.println("\n=== SAVE TIMETABLE AND REPORTS ===");
        for (int year = 1; year <= 4; year++) {
            saveFile(output.formatYearTimetable(year), "timetable_year" + year + ".txt");
        }
        saveFile(output.formatAssignmentsCsv(), "scheduled_sessions.csv");
        saveFile(output.formatUnscheduled(checker.checkAllSoft()), "unscheduled_report.txt");
        System.out.println();
        waitForEnter();
    }

    // Saves one text to the output folder and prints the result.
    private void saveFile(String text, String fileName) {
        String path = output.getOutputFolder() + "/" + fileName;
        if (output.saveToFile(text, fileName)) {
            System.out.println("Saved to " + path);
        } else {
            System.out.println("Error: " + path + " could not be saved.");
        }
    }

    // Reads a line in upper case; returns an empty text if it is blank or the input has ended.
    private String readText(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            System.out.println();
            return "";
        }
        return scanner.nextLine().trim().toUpperCase(Locale.ENGLISH);
    }

    // Asks for a session label until it is found; returns null if the answer is blank.
    private Session readSession() {
        String label = readText("Session (e.g. SENG203-L): ");
        while (!label.isEmpty()) {
            Session session = department.findSession(label);
            if (session != null) {
                return session;
            }
            System.out.println("Session " + label + " not found.");
            label = readText("Session (e.g. SENG203-L): ");
        }
        return null;
    }

    // Asks for a day, short or full name, until it is valid; returns null if the answer is blank.
    private Day readDay() {
        String text = readText("New day (Mon-Fri): ");
        while (!text.isEmpty()) {
            for (Day day : Day.values()) {
                if (text.length() >= 3 && day.name().startsWith(text)) {
                    return day;
                }
            }
            System.out.println("Please enter a day from Mon to Fri.");
            text = readText("New day (Mon-Fri): ");
        }
        return null;
    }

    // Asks for a start hour such as 13 or 13:00 until it is valid; returns -1 if the answer is blank.
    private int readHour() {
        String text = readText("New start time (09:00-16:00): ");
        while (!text.isEmpty()) {
            if (text.matches("(0?9|1[0-6])(:00)?")) {
                return Integer.parseInt(text.replace(":00", ""));
            }
            System.out.println("Please enter a full hour between 09:00 and 16:00.");
            text = readText("New start time (09:00-16:00): ");
        }
        return -1;
    }

    // Asks for a room ID until it is found; returns null if the answer is blank.
    private Room readRoom() {
        String id = readText("New room: ");
        while (!id.isEmpty()) {
            Room room = department.findRoom(id);
            if (room != null) {
                return room;
            }
            System.out.println("Room " + id + " not found.");
            id = readText("New room: ");
        }
        return null;
    }

    // Asks a yes/no question until it is answered; a blank answer means no.
    private boolean readYesNo(String prompt) {
        String answer = readText(prompt);
        while (!answer.isEmpty() && !answer.equals("Y") && !answer.equals("N")) {
            System.out.println("Please enter y or n.");
            answer = readText(prompt);
        }
        return answer.equals("Y");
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
