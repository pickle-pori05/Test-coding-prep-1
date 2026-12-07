import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BookingServiceTest {
    private BookingService service;
    private final LocalDate day = LocalDate.of(2027, 2, 10);

    // Runs before EACH test → every test starts with an empty service
    @BeforeEach
    void setUp() {
        service = new BookingService();
    }

    private LocalTime t(int hour, int minute) {
        return LocalTime.of(hour, minute);
    }

    @Test
    void normalBookingIsAccepted() {
        Booking b = service.book("01", "Misato", day, t(10, 0), t(11, 0));
        assertEquals(1, b.getId());
        assertEquals(Room.ALPHA, b.getRoom());
    }

    @Test
    void overlappingBookingIsRefused() {
        service.book("01", "Misato", day, t(10, 0), t(11, 0));
        Exception e = assertThrows(IllegalArgumentException.class,
                () -> service.book("01", "Tom", day, t(10, 30), t(11, 30)));
        assertEquals("This room is already booked at this time.", e.getMessage());
    }

    @Test
    void backToBackBookingIsAccepted() {
        service.book("01", "Misato", day, t(10, 0), t(11, 0));
        assertDoesNotThrow(() -> service.book("01", "Tom", day, t(11, 0), t(12, 0)));
    }

    @Test
    void sameTimeDifferentRoomIsAccepted() {
        service.book("01", "Misato", day, t(10, 0), t(11, 0));
        assertDoesNotThrow(() -> service.book("02", "Tom", day, t(10, 0), t(11, 0)));
    }

    @Test
    void endBeforeOrEqualStartIsRefused() {
        assertThrows(IllegalArgumentException.class,
                () -> service.book("01", "Misato", day, t(11, 0), t(10, 0)));
        assertThrows(IllegalArgumentException.class,
                () -> service.book("01", "Misato", day, t(10, 0), t(10, 0)));
    }

    @Test
    void unknownRoomIsRefused() {
        Exception e = assertThrows(IllegalArgumentException.class,
                () -> service.book("99", "Misato", day, t(10, 0), t(11, 0)));
        assertEquals("Unknown room.", e.getMessage());
    }

    @Test
    void emptyNameIsRefused() {
        assertThrows(IllegalArgumentException.class,
                () -> service.book("01", " ", day, t(10, 0), t(11, 0)));
    }

    @Test
    void listIsFilteredAndSortedByStartTime() {
        service.book("01", "B", day, t(14, 0), t(15, 0));
        service.book("01", "A", day, t(9, 0), t(10, 0));
        service.book("02", "Other room", day, t(9, 0), t(10, 0));
        service.book("01", "Other day", day.plusDays(1), t(9, 0), t(10, 0));

        List<Booking> result = service.list("01", day);

        assertEquals(2, result.size());                    // only Alpha, only this day
        assertEquals("A", result.get(0).getPerson());      // 09:00 first
        assertEquals("B", result.get(1).getPerson());      // 14:00 second
    }

    @Test
    void cancelRemovesTheBooking() {
        Booking b = service.book("01", "Misato", day, t(10, 0), t(11, 0));
        assertTrue(service.cancel(b.getId()));
        assertTrue(service.list("01", day).isEmpty());
        assertFalse(service.cancel(b.getId()));            // already cancelled
    }
}