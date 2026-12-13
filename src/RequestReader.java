import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Reads special scheduling requests from constraints.txt and adds valid requests to the department.
public class RequestReader extends InputReader {
    private int mandatoryCount;
    private int preferredCount;

    public RequestReader(String filePath) {
        super(filePath);
    }

    public int getMandatoryCount() {
        return mandatoryCount;
    }

    public int getPreferredCount() {
        return preferredCount;
    }

    // Reads and validates request lines; invalid lines are skipped with a warning.
    @Override
    public void read(Department department) {
        List<String> lines = readLines();
        int lineNo = 0;

        for (String line : lines) {
            lineNo++;
            if (line.isEmpty() || line.toLowerCase().startsWith("targetcode")) {
                continue;
            }

            String[] fields = splitLine(line, ";", 4, lineNo);
            if (fields == null) {
                continue;
            }

            String targetCode = fields[0];
            String requestType = fields[1].toUpperCase(Locale.ENGLISH);
            String priority = fields[2].toUpperCase(Locale.ENGLISH);
            String value = fields[3];

            boolean mandatory;
            if (priority.equals("MANDATORY")) {
                mandatory = true;
            } else if (priority.equals("PREFERRED")) {
                mandatory = false;
            } else {
                addWarning(lineNo, "invalid priority \"" + priority + "\" (expected MANDATORY or PREFERRED)");
                continue;
            }

            if (!mandatory && isMandatoryOnly(requestType)) {
                addWarning(lineNo, requestType + " must be MANDATORY");
                continue;
            }

            boolean added;
            switch (requestType) {
                case "FIXED_TIME" -> added = handleFixedTime(department, targetCode, mandatory, value, lineNo);
                case "FIXED_ROOM" -> added = handleFixedRoom(department, targetCode, mandatory, value, lineNo);
                case "INSTRUCTOR_UNAVAILABLE" ->
                    added = handleInstructorUnavailable(department, targetCode, value, lineNo);
                case "LAB_BEFORE_THEORY" -> added = handleLabBeforeTheory(department, targetCode, value, lineNo);
                default -> {
                    addWarning(lineNo, "unknown request type \"" + requestType + "\"");
                    added = false;
                }
            }

            if (added) {
                if (mandatory) {
                    mandatoryCount++;
                } else {
                    preferredCount++;
                }
            }
        }
    }

    // Returns true if the request type can only be MANDATORY; only LAB_BEFORE_THEORY can be PREFERRED.
    private boolean isMandatoryOnly(String requestType) {
        return requestType.equals("FIXED_TIME") || requestType.equals("FIXED_ROOM")
                || requestType.equals("INSTRUCTOR_UNAVAILABLE");
    }

    // Returns the course and session type of a target like SENG301-T; returns null with a warning if invalid.
    private CourseAndSessionType parseTargetSession(Department department, String targetCode, int lineNo) {
        if (!targetCode.endsWith("-T") && !targetCode.endsWith("-L")) {
            addWarning(lineNo, "target \"" + targetCode + "\" missing -T or -L session suffix");
            return null;
        }

        SessionType sessionType = targetCode.endsWith("-T") ? SessionType.THEORY : SessionType.LAB;
        String courseCode = courseCodeOf(targetCode);

        Course course = department.findCourse(courseCode);
        if (course == null) {
            addWarning(lineNo, "course \"" + courseCode + "\" not found in department");
            return null;
        }

        int hours = (sessionType == SessionType.THEORY) ? course.getTheoryHours() : course.getLabHours();
        if (hours <= 0) {
            addWarning(lineNo, "course \"" + courseCode + "\" has no " + sessionType + " hours");
            return null;
        }

        return new CourseAndSessionType(course, sessionType, hours);
    }

    // Adds a FIXED_TIME request; the time range must be one range as long as the session
    // and a session can have only one FIXED_TIME request.
    private boolean handleFixedTime(Department department, String targetCode, boolean mandatory, String value,
            int lineNo) {
        CourseAndSessionType target = parseTargetSession(department, targetCode, lineNo);
        if (target == null) {
            return false;
        }

        for (FixedTimeRequest request : department.getFixedTimeRequests()) {
            if (request.getCourse() == target.course && request.getSessionType() == target.sessionType) {
                addWarning(lineNo, targetCode + " already has a FIXED_TIME request");
                return false;
            }
        }

        if (value.isEmpty() || value.equalsIgnoreCase("None") || value.contains("|")) {
            addWarning(lineNo, "FIXED_TIME needs one time range like WEDNESDAY:13-16, found \"" + value + "\"");
            return false;
        }

        List<TimeSlot> slots = parseSlots(value, lineNo);
        if (slots == null) {
            return false;
        }

        if (slots.size() != target.hours) {
            addWarning(lineNo, "FIXED_TIME duration (" + slots.size() + "h) does not match "
                    + target.sessionType + " session length (" + target.hours + "h)");
            return false;
        }

        department.addRequest(new FixedTimeRequest(target.course, mandatory, target.sessionType, slots.get(0)));
        return true;
    }

    // Adds a FIXED_ROOM request; the room must exist and have the type the session needs.
    private boolean handleFixedRoom(Department department, String targetCode, boolean mandatory, String value,
            int lineNo) {
        CourseAndSessionType target = parseTargetSession(department, targetCode, lineNo);
        if (target == null) {
            return false;
        }

        String roomId = value.trim();
        Room room = department.findRoom(roomId);
        if (room == null) {
            addWarning(lineNo, "room \"" + roomId + "\" not found in department");
            return false;
        }

        if (!room.hasType(target.sessionType.getRoomType())) {
            addWarning(lineNo, "room \"" + roomId + "\" (" + room.getType() + ") does not match required "
                    + target.sessionType.getRoomType() + " for " + targetCode);
            return false;
        }

        department.addRequest(new FixedRoomRequest(target.course, mandatory, target.sessionType, room));
        return true;
    }

    // Marks the instructor of the target as unavailable on a whole day (FRIDAY) or in time ranges (FRIDAY:09-12).
    private boolean handleInstructorUnavailable(Department department, String targetCode, String value, int lineNo) {
        Instructor instructor = department.findInstructor(targetCode);
        if (instructor == null) {
            Course course = department.findCourse(courseCodeOf(targetCode));
            if (course != null) {
                instructor = course.getInstructor();
            }
        }

        if (instructor == null) {
            addWarning(lineNo, "instructor/course \"" + targetCode + "\" not found for INSTRUCTOR_UNAVAILABLE");
            return false;
        }

        List<TimeSlot> slots;
        if (value.contains(":")) {
            slots = parseSlots(value, lineNo);
            if (slots == null) {
                return false;
            }
        } else {
            Day day;
            try {
                day = Day.valueOf(value.trim().toUpperCase(Locale.ENGLISH));
            } catch (IllegalArgumentException e) {
                addWarning(lineNo, "invalid day \"" + value + "\" for INSTRUCTOR_UNAVAILABLE");
                return false;
            }
            slots = new ArrayList<>();
            for (int h = 9; h < 17; h++) {
                slots.add(new TimeSlot(day, h));
            }
        }

        for (TimeSlot slot : slots) {
            instructor.addUnavailableSlot(slot);
        }
        return true;
    }

    // Allows the lab of the target course to be placed before its theory; the value must be None.
    private boolean handleLabBeforeTheory(Department department, String targetCode, String value, int lineNo) {
        if (!value.equalsIgnoreCase("None")) {
            addWarning(lineNo, "LAB_BEFORE_THEORY value must be None, found \"" + value + "\"");
            return false;
        }

        String courseCode = courseCodeOf(targetCode);
        Course course = department.findCourse(courseCode);
        if (course == null) {
            addWarning(lineNo, "course \"" + courseCode + "\" not found for LAB_BEFORE_THEORY");
            return false;
        }

        course.setLabBeforeTheoryAllowed(true);
        return true;
    }

    // Returns the course code of a target, removing a -T or -L session suffix if present.
    private String courseCodeOf(String targetCode) {
        if (targetCode.endsWith("-T") || targetCode.endsWith("-L")) {
            return targetCode.substring(0, targetCode.length() - 2);
        }
        return targetCode;
    }

    // Holds the course, session type and length of a request target.
    private record CourseAndSessionType(Course course, SessionType sessionType, int hours) {
    }
}
