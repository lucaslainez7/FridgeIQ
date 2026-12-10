
const errorMessage = document.getElementById("error");

const params = new URLSearchParams(window.location.search);

if (params.has("error")) {
    errorMessage.textContent =
        "Registration failed. Check your details or try another email.";
}

fetch("/api/csrf", {
    credentials: "same-origin",
    cache: "no-store"
})
    .then(response => {

        if (!response.ok) {
            throw new Error("Security token unavailable");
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

        errorMessage.textContent =
            "Unable to initialize registration. Refresh the page.";

        document.getElementById("submit").disabled = true;
    });
