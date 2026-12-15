
const registerForm = document.getElementById("registerForm");
const registerMessage = document.getElementById("registerMessage");

registerForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    const username = registerForm.querySelector('[name="username"]').value.trim();
    const email = registerForm.querySelector('[name="email"]').value.trim();
    const password = registerForm.querySelector('[name="password"]').value;

    const confirmInput = registerForm.querySelector('[name="confirmPassword"]');
    const confirmPassword = confirmInput ? confirmInput.value : "";

    registerMessage.textContent = "";
    registerMessage.className = "";

    if (!username || !email || !password || !confirmPassword) {
        registerMessage.textContent = "Please complete all fields.";
        registerMessage.className = "error-message";
        return;
    }

    if (password !== confirmPassword) {
        registerMessage.textContent = "Passwords do not match.";
        registerMessage.className = "error-message";
        return;
    }

    try {
        const response = await fetch("/api/register", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            credentials: "same-origin",
            body: new URLSearchParams({
                username,
                email,
                password,
                confirmPassword
            })
        });

        const result = await response.json();

        if (response.ok) {
            registerMessage.textContent =
                "Account created! You can now log in.";
            registerMessage.className = "success-message";
            registerForm.reset();
        } else {
            registerMessage.textContent =
                result.error || "Registration failed.";
            registerMessage.className = "error-message";
        }

    } catch (error) {
        registerMessage.textContent =
            "Unable to connect to the registration service.";
        registerMessage.className = "error-message";
        console.error(error);
    }
});
