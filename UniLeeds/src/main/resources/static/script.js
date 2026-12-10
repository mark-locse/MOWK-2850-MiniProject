function openNav() {
  document.getElementById("sidebar").style.width = "250px";
  document.getElementById("main").style.marginLeft = "250px";
}

function closeNav() {
  document.getElementById("sidebar").style.width = "0";
  document.getElementById("main").style.marginLeft = "0";
} 

function requireSession() {
  document.documentElement.style.visibility = "hidden";
  fetch("/api/session", { credentials: "same-origin" })
    .then(response => {
      if (!response.ok) {
        window.location.replace("/login.html");
        return;
      }
      document.documentElement.style.visibility = "visible";
    })
    .catch(() => window.location.replace("/login.html"));
}

function returnUsername()
{
  fetch("/api/session", { credentials: "same-origin" })
    .then(response => {
      return response.json();
    })
    .then(user => {
      if (user && user.username) {
        document.getElementById("welcome-username").textContent = user.username;
      }
    })
    .catch(error => {
      console.error("Error fetching session:", error);});
}
document.addEventListener("DOMContentLoaded", returnUsername);
function logOut(event) {
  event.preventDefault();
  fetch("/logout", { method: "POST", credentials: "same-origin" })
    .catch(() => {})
    .finally(() => window.location.replace("/login.html"));
}

document.addEventListener("DOMContentLoaded", async () => {
    try {
        const response = await fetch("http://127.0.0.1:8080/profile");

        const user = await response.json();

        document.getElementById("username").textContent = user.username;
        document.getElementById("email").textContent = user.email;
        document.getElementById("role").textContent = user.role;

    } catch (error) {
        console.error("Failed to load profile:", error);
    }
});

