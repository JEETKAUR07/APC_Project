// ================== SWITCH FORMS ==================
function showLogin() {
  document.getElementById("registerForm").style.display = "none";
  document.getElementById("loginForm").style.display = "block";
}

function showRegister() {
  document.getElementById("loginForm").style.display = "none";
  document.getElementById("registerForm").style.display = "block";
}

// ================== HANDLE REGISTRATION ==================
const registerForm = document.getElementById("registerForm");
if (registerForm) {
  registerForm.addEventListener("submit", async (e) => {
    e.preventDefault();

    const name = document.getElementById("name").value.trim();
    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value;
    const role = document.getElementById("role").value;

    try {
      const response = await fetch("/api/users/register", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ name, email, password, role })
      });

      const data = await response.json();

      if (response.ok) {
        alert("✅ Registration successful! Please login.");
        showLogin();
      } else {
        alert("❌ Registration failed: " + (data.message || "Unknown error"));
      }
    } catch (err) {
      console.error(err);
      alert("Error during registration.");
    }
  });
}

// ================== HANDLE LOGIN ==================
const loginForm = document.getElementById("loginForm");
if (loginForm) {
  loginForm.addEventListener("submit", async (e) => {
    e.preventDefault();

    const username = loginForm.querySelector("input[name='username']").value.trim();
    const password = loginForm.querySelector("input[name='password']").value;

    // ✅ create BasicAuth token
    const basicAuthToken = btoa(username + ":" + password);

    try {
      // test credentials by calling a protected endpoint
      const res = await fetch("/api/trains", {
        headers: {
          "Authorization": "Basic " + basicAuthToken
        }
      });

      if (res.ok) {
        // ✅ save BasicAuth token + username for later use
        localStorage.setItem("authToken", basicAuthToken);
        localStorage.setItem("loggedIn", "true");
        localStorage.setItem("user", JSON.stringify({ username }));

        window.location.href = "index.html"; // go to dashboard
      } else {
        document.getElementById("loginMessage").textContent = "❌ Invalid username or password.";
      }
    } catch (err) {
      console.error("Login error:", err);
      document.getElementById("loginMessage").textContent = "⚠️ Login request failed.";
    }
  });
}
