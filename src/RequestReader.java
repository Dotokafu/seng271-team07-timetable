import java.util.List;

// Reads special scheduling requests from constraints.txt and adds valid requests to the department.
public class RequestReader extends InputReader {

    public RequestReader(String filePath) {
        super(filePath);
    }

    @Override
    public void read(Department department) {
        List<String> lines = readLines();
        if (lines.isEmpty()) {
            return;
        }

        int lineNo = 0;
        for (String rawLine : lines) {
            lineNo++;

            // Skip header if present
            if (lineNo == 1 && rawLine.toLowerCase().startsWith("targetcode")) {
                continue;
            }

            // Expected format: targetCode; requestType; priority; value
            String[] fields = splitLine(rawLine, ";", 4, lineNo);
            if (fields == null) {
                continue;
            }

            String targetCode = fields[0];
            String requestTypeStr = fields[1].toUpperCase();
            String priorityStr = fields[2].toUpperCase();
            String value = fields[3];

            // 1. Priority parsing (MANDATORY or PREFERRED)
            boolean mandatory;
            if (priorityStr.equals("MANDATORY")) {
                mandatory = true;
            } else if (priorityStr.equals("PREFERRED")) {
                mandatory = false;
            } else {
                addWarning(lineNo, "invalid priority \"" + priorityStr + "\" (expected MANDATORY or PREFERRED)");
                continue;
            }

            // 2. Dispatch based on requestType
            switch (requestTypeStr) {
                case "FIXED_TIME" -> handleFixedTime(department, targetCode, mandatory, value, lineNo);
                case "FIXED_ROOM" -> handleFixedRoom(department, targetCode, mandatory, value, lineNo);
                case "INSTRUCTOR_UNAVAILABLE" -> handleInstructorUnavailable(department, targetCode, value, lineNo);
                case "LAB_BEFORE_THEORY" -> handleLabBeforeTheory(department, targetCode, lineNo);
                default -> addWarning(lineNo, "unknown request type \"" + requestTypeStr + "\"");
            }
        }
    }

    // Helper: Validates that targetCode has -T or -L suffix (Karar 4) and finds the Course
    private CourseAndSessionType parseTargetSession(Department department, String targetCode, int lineNo) {
        if (!targetCode.endsWith("-T") && !targetCode.endsWith("-L")) {
            // Karar 4: Without -T or -L, show warning and ignore request
            addWarning(lineNo, "target \"" + targetCode + "\" missing -T or -L session suffix");
            return null;
        }

        SessionType sessionType = targetCode.endsWith("-T") ? SessionType.THEORY : SessionType.LAB;
        String courseCode = targetCode.substring(0, targetCode.length() - 2);

        Course course = department.findCourse(courseCode);
        if (course == null) {
            addWarning(lineNo, "course \"" + courseCode + "\" not found in department");
            return null;
        }

        // Verify that the course actually has hours for this session type
        int hours = (sessionType == SessionType.THEORY) ? course.getTheoryHours() : course.getLabHours();
        if (hours <= 0) {
            addWarning(lineNo, "course \"" + courseCode + "\" has no " + sessionType + " hours");
            return null;
        }

        return new CourseAndSessionType(course, sessionType, hours);
    }

    // Handles FIXED_TIME requests
    private void handleFixedTime(Department department, String targetCode, boolean mandatory, String value, int lineNo) {
        CourseAndSessionType target = parseTargetSession(department, targetCode, lineNo);
        if (target == null) return;

        // Value format: DAY:START-END (e.g. WEDNESDAY:13-16)
        String[] parts = value.split(":");
        if (parts.length != 2) {
            addWarning(lineNo, "invalid time slot format \"" + value + "\" for FIXED_TIME");
            return;
        }

        Day day;
        try {
            day = Day.valueOf(parts[0].trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            addWarning(lineNo, "invalid day \"" + parts[0] + "\" in FIXED_TIME request");
            return;
        }

        String[] hourParts = parts[1].split("-");
        if (hourParts.length != 2) {
            addWarning(lineNo, "invalid hour range \"" + parts[1] + "\" in FIXED_TIME request");
            return;
        }

        int startHour;
        int endHour;
        try {
            startHour = Integer.parseInt(hourParts[0].trim());
            endHour = Integer.parseInt(hourParts[1].trim());
        } catch (NumberFormatException e) {
            addWarning(lineNo, "non-numeric hour in FIXED_TIME request \"" + value + "\"");
            return;
        }

        if (startHour < 9 || endHour > 17 || startHour >= endHour) {
            addWarning(lineNo, "hours out of working range (09-17) in \"" + value + "\"");
            return;
        }

        // Karar 5: Duration check (slot duration must match session duration)
        int requestedDuration = endHour - startHour;
        if (requestedDuration != target.hours) {
            addWarning(lineNo, "FIXED_TIME duration (" + requestedDuration + "h) does not match " 
                    + target.sessionType + " session length (" + target.hours + "h)");
            return;
        }

        TimeSlot startSlot = new TimeSlot(day, startHour);
        FixedTimeRequest request = new FixedTimeRequest(target.course, mandatory, target.sessionType, startSlot);
        department.addRequest(request);
    }

    // Handles FIXED_ROOM requests
    private void handleFixedRoom(Department department, String targetCode, boolean mandatory, String value, int lineNo) {
        CourseAndSessionType target = parseTargetSession(department, targetCode, lineNo);
        if (target == null) return;

        String roomId = value.trim();
        Room room = department.findRoom(roomId);
        if (room == null) {
            addWarning(lineNo, "room \"" + roomId + "\" not found in department");
            return;
        }

        // Verify room type matches session type
        if (!room.hasType(target.sessionType.getRoomType())) {
            addWarning(lineNo, "room \"" + roomId + "\" (" + room.getType() + ") does not match required " 
                    + target.sessionType.getRoomType() + " for " + targetCode);
            return;
        }

        FixedRoomRequest request = new FixedRoomRequest(target.course, mandatory, target.sessionType, room);
        department.addRequest(request);
    }

    // Handles INSTRUCTOR_UNAVAILABLE requests
    private void handleInstructorUnavailable(Department department, String targetCode, String value, int lineNo) {
        Instructor instructor = department.findInstructor(targetCode);
        if (instructor == null) {
            // Also check if targetCode is a course whose instructor can be retrieved
            Course course = department.findCourse(targetCode);
            if (course != null) {
                instructor = course.getInstructor();
            }
        }

        if (instructor == null) {
            addWarning(lineNo, "instructor/course \"" + targetCode + "\" not found for INSTRUCTOR_UNAVAILABLE");
            return;
        }

        // Value can be a whole day (e.g. FRIDAY) or a range (e.g. FRIDAY:09-12)
        if (value.contains(":")) {
            String[] parts = value.split(":");
            Day day;
            try {
                day = Day.valueOf(parts[0].trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                addWarning(lineNo, "invalid day \"" + parts[0] + "\" in unavailable request");
                return;
            }

            String[] hourParts = parts[1].split("-");
            if (hourParts.length == 2) {
                try {
                    int start = Integer.parseInt(hourParts[0].trim());
                    int end = Integer.parseInt(hourParts[1].trim());
                    for (int h = start; h < end; h++) {
                        instructor.addUnavailableSlot(new TimeSlot(day, h));
                    }
                } catch (NumberFormatException e) {
                    addWarning(lineNo, "invalid hours in unavailable request \"" + value + "\"");
                }
            }
        } else {
            // Full day unavailable (09:00 - 17:00)
            try {
                Day day = Day.valueOf(value.trim().toUpperCase());
                for (int h = 9; h < 17; h++) {
                    instructor.addUnavailableSlot(new TimeSlot(day, h));
                }
            } catch (IllegalArgumentException e) {
                addWarning(lineNo, "invalid day \"" + value + "\" for INSTRUCTOR_UNAVAILABLE");
            }
        }
    }

    // Handles LAB_BEFORE_THEORY requests
    private void handleLabBeforeTheory(Department department, String targetCode, int lineNo) {
        String courseCode = targetCode;
        if (targetCode.endsWith("-L") || targetCode.endsWith("-T")) {
            courseCode = targetCode.substring(0, targetCode.length() - 2);
        }

        Course course = department.findCourse(courseCode);
        if (course == null) {
            addWarning(lineNo, "course \"" + courseCode + "\" not found for LAB_BEFORE_THEORY");
            return;
        }

        course.setLabBeforeTheoryAllowed(true);
    }

    // Helper tuple class
    private record CourseAndSessionType(Course course, SessionType sessionType, int hours) {}
}
