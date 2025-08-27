// Switch between forms
function showLogin() {
  document.getElementById("registerForm").style.display = "none";
  document.getElementById("loginForm").style.display = "block";
}

function showRegister() {
  document.getElementById("loginForm").style.display = "none";
  document.getElementById("registerForm").style.display = "block";
}

// ✅ Register user
document.getElementById("registerForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  const user = {
    name: document.getElementById("name").value,
    email: document.getElementById("email").value,
    password: document.getElementById("password").value
  };

  try {
    const res = await fetch("http://localhost:1134/api/users/register", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(user)
    });

    const data = await res.json();

    if (res.ok && data.success) {
      alert(data.message || "User registered successfully");
      showLogin(); // switch to login form
    } else {
      alert(data.message || "Registration failed.");
    }
  } catch (err) {
    console.error(err);
    alert("Something went wrong while registering.");
  }
});

// ✅ Login user
document.getElementById("loginForm").addEventListener("submit", async (e) => {
  e.preventDefault();
  const user = {
    email: document.getElementById("loginEmail").value,
    password: document.getElementById("loginPassword").value
  };

  try {
    const res = await fetch("http://localhost:1134/api/users/login", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(user)
    });

    const data = await res.json();

    if (res.ok && data.success) {
      alert("Welcome " + data.user.name);

      // ✅ Save login state in localStorage
      localStorage.setItem("loggedIn", "true");
      localStorage.setItem("user", JSON.stringify(data.user));

      window.location.href = "index.html"; // redirect to railway page
    } else {
      alert(data.message || "Invalid credentials.");
    }
  } catch (err) {
    console.error(err);
    alert("Something went wrong while logging in.");
  }
});
