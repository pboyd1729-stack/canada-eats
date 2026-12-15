
const loginForm = document.getElementById("loginForm");
const loginMessage = document.getElementById("loginMessage");

loginForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    const username = document.getElementById("username").value.trim();
    const password = document.getElementById("password").value;

    loginMessage.className = "";
    loginMessage.textContent = "";

    if (!username || !password) {
        loginMessage.textContent = "Please complete all fields.";
        loginMessage.className = "error-message";
        return;
    }

    try {
        const response = await fetch("/api/login", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            credentials: "same-origin",
            body: new URLSearchParams({
                username,
                password
            })
        });

        const result = await response.json();

        if (!response.ok) {
            loginMessage.textContent =
                result.error || "Unable to log in.";
            loginMessage.className = "error-message";
            return;
        }

        loginMessage.textContent = "Login successful!";
        loginMessage.className = "success-message";

        window.location.href = "restaurants.html";

    } catch (error) {
        loginMessage.textContent =
            "Unable to connect to the login service.";
        loginMessage.className = "error-message";
        console.error(error);
    }
});
