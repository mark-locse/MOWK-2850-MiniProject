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

const colourVisionPalettes = {
  standard: {
    actionBackground: "#111",
    actionText: "#fff",
    menuBackground: "#111",
    menuText: "#fff",
    timetableBackground: "#3157a4",
    timetableText: "#fff",
    sidebarBackground: "#111",
    sidebarText: "#818181"
  },
  protanopia: {
    actionBackground: "#005a9c",
    actionText: "#ffffff",
    menuBackground: "#005a9c",
    menuText: "#ffffff",
    timetableBackground: "#0072b2",
    timetableText: "#ffffff",
    sidebarBackground: "#005a9c",
    sidebarText: "#d1d1d1"
  },
  deuteranopia: {
    actionBackground: "#005a9c",
    actionText: "#ffffff",
    menuBackground: "#005a9c",
    menuText: "#ffffff",
    timetableBackground: "#0072b2",
    timetableText: "#ffffff",
    sidebarBackground: "#005a9c",
    sidebarText: "#d1d1d1"
  },
  tritanopia: {
    actionBackground: "#8a2e00",
    actionText: "#ffffff",
    menuBackground: "#8a2e00",
    menuText: "#ffffff",
    timetableBackground: "#a63d00",
    timetableText: "#ffffff",
    sidebarBackground: "#8a2e00",
    sidebarText: "#d1d1d1"
  }
};

function applyColourVision(preference) {
  const palette = colourVisionPalettes[preference] || colourVisionPalettes.standard;
  const root = document.documentElement;

  root.style.setProperty("--accessible-action-background", palette.actionBackground);
  root.style.setProperty("--accessible-action-text", palette.actionText);
  root.style.setProperty("--accessible-menu-background", palette.menuBackground);
  root.style.setProperty("--accessible-menu-text", palette.menuText);
  root.style.setProperty("--accessible-timetable-background", palette.timetableBackground);
  root.style.setProperty("--accessible-timetable-text", palette.timetableText);
  root.style.setProperty("--accessible-sidebar-background", palette.sidebarBackground);
  root.style.setProperty("--accessible-sidebar-text", palette.sidebarText);
}

document.addEventListener("DOMContentLoaded", async () => {
  const savedPreference = localStorage.getItem("colourVision") || "standard";
  applyColourVision(savedPreference);

  const colourVisionSelect = document.getElementById("colour-vision");
  if (colourVisionSelect) {
    if ([...colourVisionSelect.options].some(option => option.value === savedPreference)) {
      colourVisionSelect.value = savedPreference;
    }

    document.getElementById("save-colour-vision")?.addEventListener("click", () => {
      const preference = colourVisionSelect.value;
      localStorage.setItem("colourVision", preference);
      applyColourVision(preference);
    });
  }

  try {

        const response = await fetch("/profile");

        if (!response.ok) {
            throw new Error(`HTTP ${response.status}`);
        }

        const user = await response.json();

        document.getElementById("username").textContent = user.username;
        document.getElementById("email").textContent = user.email;
        document.getElementById("role").textContent = user.role;

    } catch (error) {
        console.error("Failed to load profile:", error);
    }
  
});



