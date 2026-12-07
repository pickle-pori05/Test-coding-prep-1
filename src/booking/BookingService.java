import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// Logic: book, list, cancel (Note.md: 5. Logic)
public class BookingService {
    private final List<Booking> bookings = new ArrayList<>(); // stored in memory
    private int nextId = 1;                                     // auto-increment ID

    // Book a room. Throws an error with a clear reason if the booking is invalid.
    public Booking book(String roomId, String person, LocalDate date,
                        LocalTime start, LocalTime end) {
        // 1. Unknown room
        Room room = Room.fromId(roomId);
        if (room == null) {
            throw new IllegalArgumentException("Unknown room.");
        }
        // 2. Empty person name
        if (person == null || person.isBlank()) {
            throw new IllegalArgumentException("Please enter a name.");
        }
        // 3. End must be after start
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("End time must be after start time.");
        }
        // 4. Overlap: same room, same date, times cross (back-to-back is OK)
        for (Booking b : bookings) {
            boolean sameRoomAndDay = b.getRoom() == room && b.getDate().equals(date);
            boolean overlaps = start.isBefore(b.getEnd()) && b.getStart().isBefore(end);
            if (sameRoomAndDay && overlaps) {
                throw new IllegalArgumentException("This room is already booked at this time.");
            }
        }
        // All checks passed: save the booking
        Booking booking = new Booking(nextId++, room, person, date, start, end);
        bookings.add(booking);
        return booking;
    }

    // List the bookings of one room on one day, sorted by start time.
    public List<Booking> list(String roomId, LocalDate date) {
        Room room = Room.fromId(roomId);
        List<Booking> result = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.getRoom() == room && b.getDate().equals(date)) {
                result.add(b);
            }
        }
        result.sort(Comparator.comparing(Booking::getStart));
        return result;
    }

    // Cancel a booking by its ID. Returns true if it was found and removed.
    public boolean cancel(int id) {
        return bookings.removeIf(b -> b.getId() == id);
    }
}