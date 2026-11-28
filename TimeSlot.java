public class TimeSlot implements ITimeSlot {
    private final IDateTime start;
    private final IDateTime end;

    public TimeSlot(IDateTime start, IDateTime end) {
        if (start == null || end == null || start.compareTo(end) >= 0)         //  the drop-off must be after the pickup
 throw new IllegalArgumentException(" drop-off must be after the pickup");
        this.start = start;
        this.end = end;
    }

    public IDateTime getStart() {
        return start;
    }

    public IDateTime getEnd() {
        return end;
    }

    public int compareTo(ITimeSlot other) {
        if (end.compareTo(other.getStart()) <= 0)
            return -1;
        if (start.compareTo(other.getEnd()) >= 0)
            return 1;
        return 0;
    }

   
    public String toString() { //  [start, end)
        return "[" + start.format() + ", " + end.format() + ")";
    }
}
