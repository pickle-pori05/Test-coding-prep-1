# Meeting Room Booking

A small meeting room booking system, built as a 1-hour coding exercise.
Users can book a room, see the bookings of a room for a day, and cancel a booking.
Overlapping bookings are refused.

## Features
- Book a room (Alpha, Beta, Gamma) with a name, date, start time and end time
- Refuse invalid bookings, with a clear reason:
  - overlapping booking in the same room ("This room is already booked at this time.")
  - end time before or equal to start time
  - unknown room
  - empty name
- Back-to-back bookings are allowed (e.g. 10:00–11:00, then 11:00–12:00)
- List the bookings of one room on one day, sorted by start time
- Cancel a booking

## Project structure
```text
src/booking/
├── Room.java                 # the 3 fixed rooms (enum)
├── Booking.java              # one booking (data)
├── BookingService.java       # all booking rules: book, list, cancel
├── BookingServiceTest.java   # JUnit 5 tests for the rules
├── BookingApplication.java   # starts the local server + 3 API routes
└── HttpHelper.java           # low-level HTTP helpers (read input, send JSON/files)
web/
├── page.html                 # screen: form, message, booking list
├── page.css
└── page.js                   # calls the API with fetch
lib/                          # JUnit 5 (junit-platform-console-standalone)
Note.md                       # requirements, assumptions, design, build log
```


## How to run
Requirements: Java 17+ and VS Code with "Extension Pack for Java".

1. Open the folder in VS Code.
2. Open `src/booking/BookingApplication.java` and click **Run** above `main`.
3. Open http://localhost:8080 in your browser.

If you see "Address already in use", stop the old server:
`lsof -ti :8080 | xargs kill`

## How to test
Open the Testing panel (flask icon) and click **Run All Tests**.
The tests cover: normal booking, overlap, back-to-back, same time in another room,
invalid time, unknown room, empty name, list (filter + sort), and cancel.

## API
| Method | Path | Parameters | Result |
|---|---|---|---|
| POST | `/api/book` | room, person, date, start, end | `{"ok":true}` or `{"ok":false,"error":"..."}` |
| GET | `/api/list` | room, date | list of bookings (JSON) |
| POST | `/api/cancel` | id | `{"ok":true/false}` |

## Design decisions
- **All rules are in `BookingService`** and tested with JUnit. The screen and the API only call it,
  so the rules cannot be skipped from the UI.
- **Rooms are an enum**: the list is fixed, so an unknown room cannot exist inside the system.
- **Overlap rule**: `newStart < existingEnd && existingStart < newEnd` (strict),
  so back-to-back bookings are allowed.
- **Java built-in HTTP server**: no framework or installation needed for a 1-hour exercise.

## Assumptions
- Data is stored in memory (no database): restarting the server clears all bookings.
- Rooms are fixed: Alpha (01), Beta (02), Gamma (03).
- No login: the user types any name.

## How I used AI
I wrote the requirements, assumptions and test plan myself (see `Note.md`).
I used AI to write code step by step, then read it, ran the tests, and checked edge cases.
For example, I broke the overlap rule on purpose to confirm that the back-to-back test catches it.

## Next steps
- Work hours (08:00–20:00) and no bookings on weekends
- Find free rooms for a time slot
- Store data in a database
- Move to Spring Boot (controller + service) and separate tests into `src/test/java`
