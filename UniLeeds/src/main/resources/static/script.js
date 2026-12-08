function openNav() {
  document.getElementById("sidebar").style.width = "250px";
  document.getElementById("main").style.marginLeft = "250px";
}

function closeNav() {
  document.getElementById("sidebar").style.width = "0";
  document.getElementById("main").style.marginLeft = "0";
} 

// Oliver Cruise
// StudentID: 201823825

// javascript for profile function

document.addEventListener("DOMContentLoaded", async () => {
    try {

      // fetches data retrieved from database

        const response = await fetch("http://127.0.0.1:8080/profile");

        const user = await response.json();

        document.getElementById("username").textContent = user.username;
        document.getElementById("email").textContent = user.email;
        document.getElementById("role").textContent = user.role;

    } catch (error) {
        console.error("Failed to load profile:", error);
    }
});

