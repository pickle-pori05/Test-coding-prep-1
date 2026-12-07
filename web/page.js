// Screen behaviour: call the Java API and show the results.
// All booking rules are checked in Java (BookingService).

const room = document.getElementById("room");
const person = document.getElementById("person");
const date = document.getElementById("date");
const start = document.getElementById("start");
const end = document.getElementById("end");
const message = document.getElementById("message");
const list = document.getElementById("list");

date.value = new Date().toISOString().slice(0, 10); // today

// Show a green (ok) or red (error) message
function showMessage(text, ok) {
  message.textContent = text;
  message.className = ok ? "message ok" : "message error";
}

// 1. Book button → POST /api/book
document.getElementById("bookButton").addEventListener("click", async () => {
  const form = new URLSearchParams({
    room: room.value, person: person.value,
    date: date.value, start: start.value, end: end.value,
  });
  const response = await fetch("/api/book", { method: "POST", body: form });
  const result = await response.json();
  showMessage(result.ok ? "Booked!" : result.error, result.ok);
  loadList();
});

// 2. Load the list → GET /api/list
async function loadList() {
  const response = await fetch(`/api/list?room=${room.value}&date=${date.value}`);
  const bookings = await response.json();

  list.innerHTML = "";
  for (const b of bookings) {
    const row = document.createElement("tr");
    row.innerHTML = `<td>${b.id}</td><td>${b.start}–${b.end}</td><td></td><td></td>`;
    row.children[2].textContent = b.person;

    // 3. Cancel button → POST /api/cancel
    const cancelButton = document.createElement("button");
    cancelButton.textContent = "Cancel";
    cancelButton.addEventListener("click", async () => {
      await fetch("/api/cancel", { method: "POST", body: new URLSearchParams({ id: b.id }) });
      showMessage("Booking cancelled.", true);
      loadList();
    });
    row.children[3].appendChild(cancelButton);

    list.appendChild(row);
  }
}

// Reload the list when the room or date changes
room.addEventListener("change", loadList);
date.addEventListener("change", loadList);
loadList();