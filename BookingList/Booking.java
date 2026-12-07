import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

// One booking (Note.md: Data → Booking)
public class Booking {
    private final int id;
    private final Room room;
    private final String person;
    private final LocalDate date;
    private final LocalTime start;
    private final LocalTime end;

    public Booking(int id, Room room, String person,
                   LocalDate date, LocalTime start, LocalTime end) {
        this.id = id;
        this.room = room;
        this.person = person;
        this.date = date;
        this.start = start;
        this.end = end;
    }

    public int getId() { return id; }
    public Room getRoom() { return room; }
    public String getPerson() { return person; }
    public LocalDate getDate() { return date; }
    public LocalTime getStart() { return start; }
    public LocalTime getEnd() { return end; }

    // Display format from Note.md: yyyy/MM/dd and HH:mm
    @Override
    public String toString() {
        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm");
        return "#" + id + " " + room.getName() + " " + date.format(dateFmt) + " "
                + start.format(timeFmt) + "-" + end.format(timeFmt) + " (" + person + ")";
    }
}