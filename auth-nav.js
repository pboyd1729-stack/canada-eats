
const nav = document.querySelector("header nav");

async function updateNavigation() {
    if (!nav) return;

    const loginLink = nav.querySelector('a[href="login.html"]');
    const registerLink = nav.querySelector('a[href="register.html"]');

    // Create Logout link
    const logoutLink = document.createElement("a");
    logoutLink.href = "#";
    logoutLink.textContent = "Logout";
    logoutLink.id = "logoutLink";
    logoutLink.style.display = "none";

    nav.appendChild(logoutLink);

    try {
        // Check login status
        const response = await fetch("/api/me", {
            credentials: "same-origin",
            cache: "no-store"
        });

        if (!response.ok) return;

        const user = await response.json();

        if (user.authenticated === true) {

            // Hide Login and Register
            if (loginLink) {
                loginLink.style.display = "none";
            }

            if (registerLink) {
                registerLink.style.display = "none";
            }

            // Show Logout
            logoutLink.style.display = "";
        }

    } catch (error) {
        console.error("Unable to check login status:", error);
    }

    // Logout user
    logoutLink.addEventListener("click", async function(event) {
        event.preventDefault();

        try {
            const response = await fetch("/api/logout", {
                method: "POST",
                credentials: "same-origin"
            });

            if (!response.ok) {
                throw new Error("Logout failed.");
            }

            // Redirect to Login page
            window.location.replace("login.html");

        } catch (error) {
            console.error("Logout error:", error);
            alert("Unable to log out. Please try again.");
        }
    });
}

updateNavigation();
