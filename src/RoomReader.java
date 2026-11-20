import java.util.List;

// Reads room records from rooms.csv and adds valid rooms to the department.
public class RoomReader extends InputReader {

    public RoomReader(String filePath) {
        super(filePath);
    }

    // Reads and validates room lines; invalid lines are skipped with a warning.
    @Override
    public void read(Department department) {
        List<String> lines = readLines();
        int lineNo = 0;

        for (String line : lines) {
            lineNo++;
            if (line.isEmpty()) {
                continue;
            }

            String[] fields = splitLine(line, ",", 4, lineNo);
            if (fields == null) {
                continue;
            }

            String roomId = fields[0];
            String typeText = fields[1];

            if (roomId.equalsIgnoreCase("roomId")) {
                continue;
            }

            if (roomId.isEmpty()) {
                addWarning(lineNo, "room ID cannot be empty");
                continue;
            }

            if (department.findRoom(roomId) != null) {
                addWarning(lineNo, "duplicate room ID \"" + roomId + "\"");
                continue;
            }

            RoomType roomType;
            if (typeText.equalsIgnoreCase("Classroom")) {
                roomType = RoomType.CLASSROOM;
            } else if (typeText.equalsIgnoreCase("Laboratory")) {
                roomType = RoomType.LABORATORY;
            } else {
                addWarning(lineNo, "invalid room type \"" + typeText + "\" (expected Classroom or Laboratory)");
                continue;
            }

            int capacity = parseNumber(fields[2], "capacity", lineNo);
            if (capacity == -1) {
                continue;
            }
            if (capacity == 0) {
                addWarning(lineNo, "capacity must be greater than 0");
                continue;
            }

            List<TimeSlot> unavailableSlots = parseSlots(fields[3], lineNo);
            if (unavailableSlots == null) {
                continue;
            }

            Room room = new Room(roomId, roomType, capacity, unavailableSlots);
            department.addRoom(room);
        }
    }
}
