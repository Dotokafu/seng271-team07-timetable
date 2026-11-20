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
            List<TimeSlot> unavailableSlots = parseSlots(slotsStr, lineNo);
            if (unavailableSlots == null) {
                continue;
            }

            // Create and add valid Room
            Room room = new Room(roomId, roomType, capacity, unavailableSlots);
            department.addRoom(room);
            seenIds.add(roomId);
        }
    }
}
