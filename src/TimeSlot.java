// A one-hour time slot: a working day and its start hour.
public class TimeSlot {
    private final Day day;
    private final int hour;

    public TimeSlot(Day day, int hour) {
        this.day = day;
        this.hour = hour;
    }

    public Day getDay() {
        return day;
    }

    public int getHour() {
        return hour;
    }

    // Returns the time slot hours later on the same day, e.g. Monday 09 + 2 = Monday 11.
    // Returns null for now; will be implemented in later weeks.
    public TimeSlot plusHours(int hours) {
        return null;
    }

}
