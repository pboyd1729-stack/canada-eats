
const loginForm = document.getElementById("loginForm");
const loginMessage = document.getElementById("loginMessage");

loginForm.addEventListener("submit", function(event) {
    event.preventDefault();

    const username = document.getElementById("username").value.trim();
    const password = document.getElementById("password").value;

    loginMessage.className = "";

    if (email === "" || password === "") {
        loginMessage.textContent = "Please complete all fields.";
        loginMessage.className = "error-message";
        return;
    }

    if (!loginForm.checkValidity()) {
        loginForm.reportValidity();
        return;
    }

    loginMessage.textContent =
        "Login interface ready. Authentication will be connected to the Java backend.";

    loginMessage.className = "success-message";
});
