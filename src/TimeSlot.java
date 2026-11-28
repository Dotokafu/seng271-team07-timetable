import java.util.Objects;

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

    // Returns the slot that is the given hours later on the same day.
    public TimeSlot plusHours(int hours) {
        return new TimeSlot(day, hour + hours);
    }

    // Returns true if both slots have the same day and hour.
    @Override
    public boolean equals(Object other) {
        if (!(other instanceof TimeSlot slot))
            return false;
        return day == slot.day && hour == slot.hour;
    }

    // Returns a hash code based on the day and hour.
    @Override
    public int hashCode() {
        return Objects.hash(day, hour);
    }
}
