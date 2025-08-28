// ✅ Authentication
function checkAuth() {
  const loggedIn = localStorage.getItem("loggedIn");
  if (!loggedIn) {
    window.location.href = "auth.html";
  } else {
    const user = JSON.parse(localStorage.getItem("user"));
    if (user && document.getElementById("welcomeUser")) {
      document.getElementById("welcomeUser").textContent = "Welcome, " + user.name;

      // ✅ Only show Add Train form if admin
      if (user.role === "admin") {
        document.getElementById("train-form-container").style.display = "block";
      }
    }
  }
}
checkAuth();

// ✅ APIs
const TRAIN_API = "http://localhost:1134/api/trains";
const PASSENGER_API = "http://localhost:1134/api/passengers";
const BOOKING_API = "http://localhost:1134/api/bookings";
const WAITLIST_API = "http://localhost:1134/api/waitinglist";

// ================= TRAINS =================
async function fetchTrains() {
  try {
    const res = await fetch(TRAIN_API);
    const trains = await res.json();
    const tbody = document.querySelector("#train-list tbody");
    const trainSelect = document.getElementById("trainSelect");
    tbody.innerHTML = "";
    trainSelect.innerHTML = "<option value=''>Select Train</option>";

    trains.forEach(train => {
      const row = document.createElement("tr");
      row.innerHTML = `
        <td>${train.name}</td>
        <td>${train.source}</td>
        <td>${train.destination}</td>
        <td>${train.seatsAvailable}</td>
        <td><button onclick="bookWithTrain(${train.id})">🎟️ Book</button></td>
      `;
      tbody.appendChild(row);

      trainSelect.innerHTML += `<option value="${train.id}">${train.name} (${train.source}→${train.destination})</option>`;
    });
  } catch (err) {
    console.error(err);
  }
}

// Add train (only admin can trigger this form)
const trainForm = document.getElementById("train-form");
if (trainForm) {
  trainForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    const train = {
      name: document.getElementById("name").value,
      source: document.getElementById("source").value,
      destination: document.getElementById("destination").value,
      seatsAvailable: parseInt(document.getElementById("seats").value)
    };
    await fetch(TRAIN_API, { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(train) });
    fetchTrains();
    e.target.reset();
  });
}

// ================= PASSENGERS =================
async function fetchPassengers() {
  try {
    const res = await fetch(PASSENGER_API);
    const passengers = await res.json();
    const tbody = document.querySelector("#passenger-list tbody");
    const passengerSelect = document.getElementById("passengerSelect");
    tbody.innerHTML = "";
    passengerSelect.innerHTML = "<option value=''>Select Passenger</option>";

    passengers.forEach(p => {
      tbody.innerHTML += `<tr><td>${p.name}</td><td>${p.age}</td><td>${p.gender}</td></tr>`;
      passengerSelect.innerHTML += `<option value="${p.id}">${p.name} (${p.age}, ${p.gender})</option>`;
    });
  } catch (err) {
    console.error(err);
  }
}

// Add passenger
document.getElementById("passenger-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  const passenger = {
    name: document.getElementById("pname").value,
    age: parseInt(document.getElementById("page").value),
    gender: document.getElementById("pgender").value
  };
  await fetch(PASSENGER_API, { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(passenger) });
  fetchPassengers();
  e.target.reset();
});

// ================= BOOKINGS =================
async function fetchBookings() {
  const res = await fetch(BOOKING_API);
  const bookings = await res.json();
  const tbody = document.querySelector("#booking-list tbody");
  tbody.innerHTML = "";
  bookings.forEach(b => {
    tbody.innerHTML += `
      <tr>
        <td>${b.id}</td>
        <td>${b.passenger.name}</td>
        <td>${b.train.name}</td>
        <td>${b.status}</td>
        <td><button onclick="cancelBooking(${b.id})">❌ Cancel</button></td>
      </tr>`;
  });
}

// Book ticket
document.getElementById("booking-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  const booking = {
    passengerId: document.getElementById("passengerSelect").value,
    trainId: document.getElementById("trainSelect").value
  };
  await fetch(BOOKING_API, { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(booking) });
  fetchBookings();
  e.target.reset();
});

// Book directly from train row
function bookWithTrain(trainId) {
  document.getElementById("trainSelect").value = trainId;
  window.location.hash = "#bookings";
}

// Cancel booking
async function cancelBooking(id) {
  await fetch(`${BOOKING_API}/${id}`, { method: "DELETE" });
  fetchBookings();
}

// ================= WAITING LIST =================
async function fetchWaitingList() {
  const res = await fetch(WAITLIST_API);
  const list = await res.json();
  let html = `<h3>Waiting List</h3><ul>`;
  list.forEach(w => {
    html += `<li>${w.passenger.name} → ${w.train.name}</li>`;
  });
  html += "</ul>";
  document.getElementById("result").innerHTML = html;
}

// ================= LOGOUT =================
function logout() {
  localStorage.clear();
  window.location.href = "auth.html";
}

// ================= INIT =================
fetchTrains();
fetchPassengers();
fetchBookings();
