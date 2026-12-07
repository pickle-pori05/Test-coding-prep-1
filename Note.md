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

### Nice to have (discuss later)
1. Find free rooms for a given time slot.
2. Office hours only (08:00–20:00).
3. A simple interface: command-line menu or REST API.

### Questions / assumptions
- 

## 2. Screens / features

### Booking screen (Must)
1. **Reservation form**
   - Fields: room name, person name, date, start time, end time.
2. **Result pop-up (validation)**
   - Success: the booking is saved.
     - Back-to-back bookings are accepted.
   - Failure: the booking is refused, with a clear reason:
     - "This room is already booked at this time." (overlap)
     - "End time must be after start time." (invalid time)
     - "Unknown room." (room does not exist)
3. **Booking list**
   - Filter by room and date.
   - Sorted by start time (earliest first).
4. **Cancel button**
   - Cancel a booking from the list.

### Nice to have (discuss later)
1. Free room search for a given time slot.
2. Office hours check (08:00–20:00).
3. Interface choice: command-line menu or REST API.

## 3. Data
- 

## 4. Build log (AI + my changes)
- 

## 5. Tests & bugs
- 

## 6. Not done / next steps
-