// ================= AUTH CHECK =================
function checkAuth() {
  const loggedIn = localStorage.getItem("loggedIn");
  const navLogin = document.getElementById("nav-login");
  const navLogout = document.getElementById("nav-logout");

  if (!loggedIn) {
    // User is NOT logged in
    if (navLogin) navLogin.style.display = "inline-block";
    if (navLogout) navLogout.style.display = "none";
  } else {
    // User is logged in
    const user = JSON.parse(localStorage.getItem("user"));
    if (user && document.getElementById("welcomeUser")) {
      document.getElementById("welcomeUser").textContent = `Welcome,  ${user.username}`;

      // ✅ Only show Add Train form if admin
      if (user.role === "admin" && document.getElementById("train-form-container")) {
        document.getElementById("train-form-container").style.display = "block";
      }
    }

    if (navLogin) navLogin.style.display = "none";
    if (navLogout) navLogout.style.display = "inline-block";
  }
}

document.addEventListener("DOMContentLoaded", checkAuth);

// ================= API ENDPOINTS =================
const TRAIN_API = "http://localhost:1134/api/trains";
const PASSENGER_API = "http://localhost:1134/api/passengers";
const BOOKING_API = "http://localhost:1134/api/bookings";
const WAITLIST_API = "http://localhost:1134/api/waitinglist";

// ================= TRAINS =================
async function fetchTrains() {
  try {
    const res = await fetch(TRAIN_API);
    const trains = await res.json();

    // Train table (if exists)
    const tbody = document.querySelector("#train-list tbody");
    if (tbody) {
      tbody.innerHTML = "";
      trains.forEach(train => {
        const row = document.createElement("tr");
        row.innerHTML = `
          <td>${train.id}</td>
          <td>${train.name}</td>
          <td>${train.source}</td>
          <td>${train.destination}</td>
          <td>${train.seatsAvailable}</td>
          <td>
            <button onclick="bookTrain(${train.id})">🎟️ Book</button>
          </td>
        `;
        tbody.appendChild(row);
      });
    }

    // Train dropdown (if exists)
    const trainSelect = document.getElementById("trainSelect");
    if (trainSelect) {
      trainSelect.innerHTML = "<option value=''>Select Train</option>";
      trains.forEach(train => {
        trainSelect.innerHTML += `<option value="${train.id}">${train.name} (${train.source} → ${train.destination})</option>`;
      });
    }
  } catch (err) {
    console.error("Error fetching trains:", err);
  }
}

// Add train (only admin)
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

    try {
      await fetch(TRAIN_API, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(train)
      });
      fetchTrains();
      e.target.reset();
    } catch (err) {
      console.error("Error adding train:", err);
    }
  });
}

// ================= PASSENGERS =================
async function fetchPassengers() {
  try {
    const res = await fetch(PASSENGER_API);
    const passengers = await res.json();

    // Passenger dropdown (if exists)
    const passengerSelect = document.getElementById("passengerSelect");
    if (passengerSelect) {
      passengerSelect.innerHTML = "<option value=''>Select Passenger</option>";
      passengers.forEach(p => {
        passengerSelect.innerHTML += `<option value="${p.id}">${p.name} (${p.age}, ${p.gender})</option>`;
      });
    }

    // Passenger table (if exists)
    const tbody = document.querySelector("#passenger-list tbody");
    if (tbody) {
      tbody.innerHTML = "";
      passengers.forEach(p => {
        const row = document.createElement("tr");
        row.innerHTML = `
          <td>${p.id}</td>
          <td>${p.name}</td>
          <td>${p.age}</td>
          <td>${p.gender}</td>
        `;
        tbody.appendChild(row);
      });
    }
  } catch (err) {
    console.error("Error fetching passengers:", err);
  }
}

// Add passenger
const passengerForm = document.getElementById("passenger-form");
if (passengerForm) {
  passengerForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    const passenger = {
      name: document.getElementById("pname").value,
      age: parseInt(document.getElementById("page").value),
      gender: document.getElementById("pgender").value
    };

    try {
      await fetch(PASSENGER_API, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(passenger)
      });
      fetchPassengers();
      e.target.reset();
    } catch (err) {
      console.error("Error adding passenger:", err);
    }
  });
}

// ================= BOOKINGS =================
async function fetchBookings() {
  try {
    const res = await fetch(BOOKING_API);
    const bookings = await res.json();
    const tbody = document.querySelector("#booking-list tbody");
    if (!tbody) return;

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
  } catch (err) {
    console.error("Error fetching bookings:", err);
  }
}

// Book ticket via form
const bookingForm = document.getElementById("booking-form");
if (bookingForm) {
  bookingForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    const booking = {
      passengerId: document.getElementById("passengerSelect").value,
      trainId: document.getElementById("trainSelect").value
    };

    try {
      await fetch(BOOKING_API, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(booking)
      });
      fetchBookings();
      fetchTrains();
      fetchWaitingList();
      e.target.reset();
    } catch (err) {
      console.error("Error booking ticket:", err);
    }
  });
}

// Book ticket directly from train table
async function bookTrain(trainId) {
  const passengerId = document.getElementById("passengerSelect")?.value;
  if (!passengerId) {
    alert("Please select a passenger first!");
    return;
  }
  try {
    await fetch(BOOKING_API, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ trainId, passengerId })
    });
    fetchBookings();
    fetchTrains();
    fetchWaitingList();
  } catch (err) {
    console.error("Error booking train:", err);
  }
}

// Cancel booking
async function cancelBooking(id) {
  try {
    await fetch(`${BOOKING_API}/${id}`, { method: "DELETE" });
    fetchBookings();
    fetchTrains();
    fetchWaitingList();
  } catch (err) {
    console.error("Error canceling booking:", err);
  }
}

// ================= WAITING LIST =================
async function fetchWaitingList() {
  try {
    const res = await fetch(WAITLIST_API);
    const list = await res.json();

    const tbody = document.getElementById("waiting-list-body");
    if (!tbody) return;

    tbody.innerHTML = "";

    if (list.length === 0) {
      tbody.innerHTML = `<tr><td colspan="3">✅ No one is in the waiting list</td></tr>`;
    } else {
      list.forEach(w => {
        const row = document.createElement("tr");
        row.innerHTML = `
          <td>${w.id}</td>
          <td>${w.passenger.name}</td>
          <td>${w.train.name}</td>
          <td>${w.status}</td>
        `;
        tbody.appendChild(row);
      });
    }
  } catch (err) {
    console.error("Error fetching waiting list:", err);
  }
}

// ================= LOGOUT =================
function logout() {
  localStorage.removeItem("loggedIn");
  localStorage.removeItem("user");
  window.location.href = "index.html";
}

// ================= INIT =================
if (document.querySelector("#train-list tbody") || document.getElementById("trainSelect")) {
  fetchTrains();
}
if (document.querySelector("#passenger-list tbody") || document.getElementById("passengerSelect")) {
  fetchPassengers();
}
if (document.querySelector("#booking-list tbody")) {
  fetchBookings();
}
if (document.getElementById("waiting-list-body")) {
  fetchWaitingList();
}
