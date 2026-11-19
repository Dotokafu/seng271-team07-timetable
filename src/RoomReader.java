import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Reads room records from rooms.csv and adds valid rooms to the department.
public class RoomReader extends InputReader {

    public RoomReader(String filePath) {
        super(filePath);
    }

    @Override
    public void read(Department department) {
        List<String> lines = readLines();
        if (lines.isEmpty()) {
            return;
        }

        Set<String> seenIds = new HashSet<>();
        int lineNo = 0;

        for (String rawLine : lines) {
            lineNo++;

            // Expected fields: roomId, type, capacity, unavailableSlots
            String[] fields = splitLine(rawLine, ",", 4, lineNo);
            if (fields == null) {
                continue;
            }

            String roomId = fields[0];
            String typeStr = fields[1];
            String capacityStr = fields[2];
            String slotsStr = fields[3];

            // Skip header line if present
            if (lineNo == 1 && roomId.equalsIgnoreCase("roomId")) {
                continue;
            }

            // 1. Room ID validation
            if (roomId.isEmpty()) {
                addWarning(lineNo, "room ID cannot be empty");
                continue;
            }

            // Karar 6: Duplicate ID check
            if (seenIds.contains(roomId) || department.findRoom(roomId) != null) {
                addWarning(lineNo, "duplicate room ID \"" + roomId + "\"");
                continue;
            }

            // 2. Room Type validation (Classroom / Laboratory)
            RoomType roomType;
            if (typeStr.equalsIgnoreCase("Classroom")) {
                roomType = RoomType.CLASSROOM;
            } else if (typeStr.equalsIgnoreCase("Laboratory")) {
                roomType = RoomType.LABORATORY;
            } else {
                addWarning(lineNo, "invalid room type \"" + typeStr + "\" (expected Classroom or Laboratory)");
                continue;
            }

            // 3. Capacity validation (> 0)
            int capacity = parseNumber(capacityStr, "capacity", lineNo);
            if (capacity <= 0) {
                if (capacity == 0) {
                    addWarning(lineNo, "capacity must be greater than 0");
                }
                continue;
            }

            // 4. Unavailable slots parsing
            List<TimeSlot> unavailableSlots = parseUnavailableSlots(slotsStr, lineNo);
            if (unavailableSlots == null) {
                continue;
            }

            // Create and add valid Room
            Room room = new Room(roomId, roomType, capacity, unavailableSlots);
            department.addRoom(room);
            seenIds.add(roomId);
        }
    }

    // Parses slot expressions like "MONDAY:09-12|WEDNESDAY:13-15" or "None"
    private List<TimeSlot> parseUnavailableSlots(String text, int lineNo) {
        List<TimeSlot> slots = new ArrayList<>();
        if (text == null || text.isEmpty() || text.equalsIgnoreCase("None")) {
            return slots;
        }

        // Multiple ranges are separated by '|' as per SRS v2
        String[] ranges = text.split("\\|");
        for (String range : ranges) {
            range = range.trim();
            if (range.isEmpty()) continue;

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
