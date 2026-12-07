# Notes

## 1. Requirements

### Must
1. Book a room: room name, person name, date, start time, end time.
2. Refuse overlapping bookings for the same room.
   - Back-to-back bookings are allowed (e.g. Alpha 10:00–11:00, then Alpha 11:00–12:00).
3. Refuse invalid bookings:
   - end time before or equal to start time
   - unknown room
4. List all bookings of a given room on a given day, sorted by start time.
5. Cancel a booking.

### Nice to have (later, if time)
1. Find free rooms for a given time slot.
2. Work hours only (08:00–20:00), no bookings on weekends.
3. Other interface: command-line menu or REST API.

## 2. Assumptions
1. Data is stored in memory (no database).
2. Rooms are fixed: Alpha (01), Beta (02), Gamma (03).
3. Each booking has a unique ID (used to cancel).
4. Interface: simple Swing GUI (form + pop-ups).
5. Work hours: 08:00–20:00, Monday to Friday (Nice to have).

## 3. Screens
1. Reservation form: room, person, date, start time, end time.
2. Result pop-up: success, or error with a clear reason.
3. Booking list: filter by room and date, sorted by start time.
4. Cancel button: cancel the selected booking.

## 4. Data

### Room (fixed)
| id | name  |
|----|-------|
| 01 | Alpha |
| 02 | Beta  |
| 03 | Gamma |

### Booking
- id: int (auto-increment, unique)
- roomId: String ("01" / "02" / "03")
- person: String (not empty)
- date: LocalDate (shown as yyyy/MM/dd)
- start: LocalTime (shown as HH:mm)
- end: LocalTime (shown as HH:mm)

## 5. Logic (BookingService)
- book(roomId, person, date, start, end) → Booking, or error:
  - unknown room → "Unknown room."
  - empty person name → "Please enter a name."
  - end <= start → "End time must be after start time."
  - overlap (same room, same date) → "This room is already booked at this time."
- list(roomId, date) → bookings sorted by start time
- cancel(id) → remove the booking

## 6. Test plan
- normal booking → OK
- overlap → refused
- back-to-back → OK
- end <= start → refused
- unknown room → refused
- empty person name → refused
- same time, different room → OK
- cancel → removed from the list

## 7. Build log (AI + my changes)
1. Planning
   - Prompt: "This is the definition based on the requirements. We will discuss the nice-to-have features later. Clean this up following the .md structure first. Do not build yet."
   - What I changed: added assumptions and data definition based on the whole picture (use case).
2. Clean-up
   - Asked AI to review the notes. It found duplicated sections, contradictions (room IDs, work hours) and a missing booking ID.
   - What I changed: fixed rooms (Alpha 01 / Beta 02 / Gamma 03), work hours 08:00, added booking ID, logic and test plan.

## 8. Tests & bugs
- https://docs.google.com/spreadsheets/d/1Madg8G-04tG3OrujsOQ0gSfD1a2PvmJ0UT0MRrz_v5Y/edit?gid=0#gid=0

## 9. Not done / next steps
-