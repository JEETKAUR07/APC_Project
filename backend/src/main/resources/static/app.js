// ✅ Check authentication (using localStorage)
function checkAuth() {
  const loggedIn = localStorage.getItem("loggedIn");
  if (!loggedIn) {
    window.location.href = "auth.html"; // back to login/register
  } else {
    const user = JSON.parse(localStorage.getItem("user"));
    if (user && document.getElementById("welcomeUser")) {
      document.getElementById("welcomeUser").textContent = "Welcome, " + user.name;
    }
  }
}

checkAuth(); // check on page load

const TRAIN_API = "http://localhost:1134/api/trains";
const PASSENGER_API = "http://localhost:1134/api/passengers";
const BOOKING_API = "http://localhost:1134/api/bookings";

// ✅ Fetch and display trains
async function fetchTrains() {
  try {
    const res = await fetch(TRAIN_API);
    if (!res.ok) throw new Error("Failed to fetch trains");
    const trains = await res.json();
    const list = document.getElementById("train-list");
    list.innerHTML = "";

    trains.forEach(train => {
      const li = document.createElement("li");
      li.textContent = `${train.name} (${train.source} → ${train.destination}) | Seats: ${train.seatsAvailable}`;
      list.appendChild(li);
    });
  } catch (err) {
    document.getElementById("train-list").innerHTML = `<li>Error: ${err.message}</li>`;
  }
}

// ✅ Add Train
document.getElementById("train-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  try {
    const train = {
      name: document.getElementById("name").value,
      source: document.getElementById("source").value,
      destination: document.getElementById("destination").value,
      seatsAvailable: parseInt(document.getElementById("seats").value) // FIXED
    };

    const res = await fetch(TRAIN_API, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(train)
    });

    if (!res.ok) throw new Error("Failed to add train");

    fetchTrains();
    e.target.reset();
  } catch (err) {
    document.getElementById("result").innerHTML = `<p style="color:red;">${err.message}</p>`;
  }
});

// ✅ Passenger Details
async function fetchPassengers() {
  try {
    const res = await fetch(PASSENGER_API);
    if (!res.ok) throw new Error("Failed to fetch passengers");
    const data = await res.json();
    document.getElementById("result").innerHTML =
      "<h3>Passenger Details</h3><pre>" + JSON.stringify(data, null, 2) + "</pre>";
  } catch (err) {
    document.getElementById("result").innerHTML = `<p style="color:red;">${err.message}</p>`;
  }
}

// ✅ Cancel Booking
async function cancelTicket() {
  const bookingId = prompt("Enter Booking ID to cancel:");
  if (!bookingId) return;
  try {
    const res = await fetch(`${BOOKING_API}/${bookingId}`, { method: "DELETE" });
    if (!res.ok) throw new Error("Failed to cancel booking");
    document.getElementById("result").innerHTML =
      `<p>Booking ${bookingId} cancelled successfully.</p>`;
  } catch (err) {
    document.getElementById("result").innerHTML = `<p style="color:red;">${err.message}</p>`;
  }
}

// ✅ Waiting List (optional - backend must implement)
async function fetchWaitingList() {
  try {
    const res = await fetch("http://localhost:1134/api/waitinglist");
    if (!res.ok) throw new Error("Failed to fetch waiting list");
    const data = await res.json();
    document.getElementById("result").innerHTML =
      "<h3>Waiting List</h3><pre>" + JSON.stringify(data, null, 2) + "</pre>";
  } catch (err) {
    document.getElementById("result").innerHTML = `<p style="color:red;">${err.message}</p>`;
  }
}

// ✅ Logout
function logout() {
  localStorage.removeItem("loggedIn");
  localStorage.removeItem("user");
  window.location.href = "auth.html"; // back to login
}

// ✅ Load trains on page load
fetchTrains();
