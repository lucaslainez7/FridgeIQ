
const message = document.getElementById("message");
const params = new URLSearchParams(window.location.search);

if (params.has("registered")) {
    message.style.color = "#22c55e";
    message.textContent = "Account created successfully!";
}

if (params.has("error")) {
    message.style.color = "#f87171";
    message.textContent = "Invalid email or password.";
}

if (params.has("logout")) {
    message.style.color = "#22c55e";
    message.textContent = "You have been logged out.";
}

fetch("/api/csrf", {
    credentials: "same-origin",
    cache: "no-store"
})
    .then(response => {
        if (!response.ok) {
            throw new Error("CSRF unavailable");
        }

        return response.json();
    })
    .then(data => {

        if (!data.parameterName || !data.token) {
            throw new Error("Invalid CSRF token");
        }

        const csrf = document.getElementById("csrf");

        csrf.name = data.parameterName;
        csrf.value = data.token;

        document.getElementById("submit").disabled = false;
    })
    .catch(() => {
        message.style.color = "#f87171";
        message.textContent =
            "Security initialization failed. Refresh the page.";
    });
