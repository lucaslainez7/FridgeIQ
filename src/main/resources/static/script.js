
// ==============================
// FRIDGEIQ APPLICATION
// Developed by Lucas Lainez
// ==============================

const API = "/api/foods";
const RECIPE_API = "/api/recipes";
const SHOPPING_API = "/api/shopping";

let foods = [];
let recipes = [];
let shoppingItems = [];

const $ = id => document.getElementById(id);

// ==============================
// NAVIGATION
// ==============================

const pageTitles = {
    dashboard: "Kitchen Dashboard",
    inventory: "Food Inventory",
    recipes: "Smart Recipe Recommendations",
    shopping: "Smart Shopping List",
    alerts: "Expiration Alerts"
};

function showPage(page) {

    if (!pageTitles[page]) return;

    document.querySelectorAll(".page")
        .forEach(section => {
            section.classList.remove("active");
        });

    $(page).classList.add("active");

    document.querySelectorAll(".nav-link")
        .forEach(button => {

            button.classList.toggle(
                "active",
                button.dataset.page === page
            );
        });

    $("pageTitle").textContent = pageTitles[page];

    window.scrollTo({
        top: 0,
        behavior: "smooth"
    });
}

document.querySelectorAll(".nav-link")
    .forEach(button => {

        button.addEventListener("click", () => {
            showPage(button.dataset.page);
        });
    });

// ==============================
// API REQUEST HANDLER
// ==============================

async function request(url, options = {}) {

    const method = (options.method || "GET").toUpperCase();

    const headers = new Headers(options.headers || {});

    if (!["GET", "HEAD", "OPTIONS"].includes(method)) {

        const csrfResponse = await fetch("/api/csrf", {
            credentials: "same-origin"
        });

        if (!csrfResponse.ok) {
            throw new Error("Unable to retrieve CSRF token.");
        }

        const csrf = await csrfResponse.json();

        headers.set(csrf.headerName, csrf.token);
    }

    const response = await fetch(url, {
        ...options,
        headers,
        credentials: "same-origin"
    });

    if (!response.ok) {
        throw new Error("Request failed: " + response.status);
    }

    if (response.status === 204) {
        return null;
    }

    const body = await response.text();

    return body ? JSON.parse(body) : null;
}

// ==============================
// LOAD FOOD INVENTORY
// ==============================

async function loadFoods() {

    try {

        foods = await request(API);

        renderFoods();
        updateDashboard();
        renderAlerts();

        await loadRecipes();

    } catch (error) {

        showMessage(error.message);

        $("dashboardAlerts").textContent =
            "Unable to load inventory: " +
            error.message;
    }
}

// ==============================
// DISPLAY FOOD INVENTORY
// ==============================

function renderFoods() {

    const table = $("foodTable");

    const search = $("search")
        .value.toLowerCase();

    table.replaceChildren();

    const filtered = foods.filter(food =>

        food.name.toLowerCase().includes(search) ||

        food.category.toLowerCase().includes(search)
    );

    filtered.forEach(food => {

        const row = document.createElement("tr");

        const values = [
            food.name,
            food.category,
            food.quantity,
            food.expirationDate,
            food.status
        ];

        values.forEach((value, index) => {

            const cell =
                document.createElement("td");

            cell.textContent = value;

            if (index === 4) {

                cell.className =
                    food.status === "Expired"
                        ? "expired"
                        : food.status === "Expiring Soon"
                            ? "expiring"
                            : "fresh";
            }

            row.appendChild(cell);
        });

        const actions =
            document.createElement("td");

        const editButton =
            document.createElement("button");

        editButton.textContent = "Edit";

        editButton.onclick = () =>
            editFood(food.id);

        const deleteButton =
            document.createElement("button");

        deleteButton.textContent = "Delete";

        deleteButton.className = "delete-button";

        deleteButton.onclick = () =>
            deleteFood(food.id);

        actions.append(
            editButton,
            deleteButton
        );

        row.appendChild(actions);

        table.appendChild(row);
    });

    if (filtered.length === 0) {

        const row = table.insertRow();

        const cell = row.insertCell();

        cell.colSpan = 6;

        cell.textContent = "No food items found.";
    }
}

// ==============================
// DASHBOARD STATISTICS
// ==============================

function updateDashboard() {

    const total = foods.length;

    const fresh = foods.filter(food =>
        food.status === "Fresh"
    ).length;

    const expiring = foods.filter(food =>
        food.status === "Expiring Soon"
    ).length;

    const expired = foods.filter(food =>
        food.status === "Expired"
    ).length;

    $("totalItems").textContent = total;

    $("expiringItems").textContent = expiring;

    $("expiredItems").textContent = expired;

    $("freshCount").textContent = fresh;

    $("soonCount").textContent = expiring;

    $("badCount").textContent = expired;

    const freshPercentage =
        total ? (fresh / total) * 100 : 0;

    const expiringPercentage =
        total ? (expiring / total) * 100 : 0;

    $("freshPercent").textContent =
        Math.round(freshPercentage) + "%";

    const secondStop =
        freshPercentage + expiringPercentage;

    $("healthRing").style.background = total
        ? `conic-gradient(
            #15803d 0% ${freshPercentage}%,
            #d69e2e ${freshPercentage}% ${secondStop}%,
            #dc2626 ${secondStop}% 100%
        )`
        : "#e2e8f0";
}

// ==============================
// ADD OR UPDATE FOOD
// ==============================

$("foodForm").addEventListener(
    "submit", async event => {

        event.preventDefault();

        const id = $("foodId").value;

        const food = {

            name: $("name").value.trim(),

            category: $("category").value,

            quantity: Number($("quantity").value),

            expirationDate:
            $("expirationDate").value
        };

        if (!food.name) {

            showMessage("Enter a food name.");

            return;
        }

        try {

            await request(
                id ? `${API}/${id}` : API,
                {
                    method: id ? "PUT" : "POST",

                    headers: {
                        "Content-Type": "application/json"
                    },

                    body: JSON.stringify(food)
                }
            );

            resetFoodForm();

            showMessage(
                id ? "Food updated successfully."
                    : "Food added successfully."
            );

            await loadFoods();

        } catch (error) {

            showMessage(error.message);
        }
    }
);

// ==============================
// RESET FOOD FORM
// ==============================

function resetFoodForm() {

    $("foodForm").reset();

    $("foodId").value = "";

    $("submitButton").textContent = "Add Food";
}

// ==============================
// EDIT FOOD
// ==============================

function editFood(id) {

    const food = foods.find(item =>
        item.id === id
    );

    if (!food) return;

    showPage("inventory");

    $("foodId").value = food.id;

    $("name").value = food.name;

    $("category").value = food.category;

    $("quantity").value = food.quantity;

    $("expirationDate").value =
        food.expirationDate;

    $("submitButton").textContent =
        "Update Food";

    $("foodForm").scrollIntoView({
        behavior: "smooth"
    });
}

// ==============================
// DELETE FOOD
// ==============================

async function deleteFood(id) {

    if (!confirm("Remove this food item?")) {
        return;
    }

    try {

        await request(`${API}/${id}`, {
            method: "DELETE"
        });

        if ($("foodId").value === String(id)) {

            resetFoodForm();
        }

        showMessage("Food removed successfully.");

        await loadFoods();

    } catch (error) {

        showMessage(error.message);
    }
}

function showMessage(message) {

    $("message").textContent = message;
}

$("search").addEventListener(
    "input", renderFoods
);

// ==============================
// EXPIRATION ALERTS
// ==============================

function renderAlerts() {

    const alerts = foods.filter(food =>

        food.status === "Expired" ||

        food.status === "Expiring Soon"
    );

    alerts.sort((a, b) =>

        a.expirationDate.localeCompare(
            b.expirationDate
        )
    );

    displayAlerts(
        "dashboardAlerts",
        alerts.slice(0, 3)
    );

    displayAlerts("allAlerts", alerts);
}

function displayAlerts(containerId, alerts) {

    const container = $(containerId);

    container.replaceChildren();

    if (alerts.length === 0) {

        const message =
            document.createElement("p");

        message.className = "empty-state";

        message.textContent =
            "No expiration alerts.";

        container.appendChild(message);

        return;
    }

    alerts.forEach(food => {

        const card =
            document.createElement("div");

        card.className =
            food.status === "Expired"
                ? "alert-item danger"
                : "alert-item warning";

        const title =
            document.createElement("strong");

        title.textContent =
            food.name + " — " + food.status;

        const description =
            document.createElement("p");

        description.textContent =
            "Expiration date: " +
            food.expirationDate +
            " | Quantity: " +
            food.quantity;

        card.append(title, description);

        container.appendChild(card);
    });
}

// ==============================
// LOAD RECIPE RECOMMENDATIONS
// ==============================

async function loadRecipes() {

    try {

        recipes = await request(RECIPE_API);

        recipes.sort((a, b) =>
            b.matchPercentage - a.matchPercentage
        );

        $("recipeCount").textContent =
            recipes.filter(recipe =>
                recipe.matchPercentage > 0
            ).length;

        renderRecipes(
            "recipeContainer",
            recipes
        );

        renderRecipes(
            "topRecipes",
            recipes.filter(recipe =>
                recipe.matchPercentage > 0
            ).slice(0, 3)
        );

    } catch (error) {

        $("recipeContainer").textContent =
            "Unable to load recipes: " +
            error.message;

        $("topRecipes").textContent =
            "Unable to load recommendations.";
    }
}

// ==============================
// DISPLAY RECIPE CARDS
// ==============================

function renderRecipes(containerId, recipeList) {

    const container = $(containerId);

    container.replaceChildren();

    if (recipeList.length === 0) {

        container.textContent =
            "No matching recipes available.";

        return;
    }

    recipeList.forEach(recipe => {

        const card =
            document.createElement("div");

        card.className = "recipe-card";

        const title =
            document.createElement("h3");

        title.textContent = recipe.name;

        const score =
            document.createElement("div");

        score.className = "match-score";

        score.textContent =
            recipe.matchPercentage + "% Match";

        const track =
            document.createElement("div");

        track.className = "match-track";

        const fill =
            document.createElement("div");

        fill.className = "match-fill";

        fill.style.width =
            recipe.matchPercentage + "%";

        const color =
            recipe.matchPercentage === 100
                ? "#15803d"
                : recipe.matchPercentage >= 50
                    ? "#d69e2e"
                    : "#dc2626";

        fill.style.backgroundColor = color;

        score.style.color = color;

        track.appendChild(fill);

        const available =
            document.createElement("p");

        available.className =
            "available-ingredients";

        available.textContent =
            "Available: " +
            (recipe.availableIngredients.join(", ")
                || "None");

        const missing =
            document.createElement("p");

        missing.className =
            "missing-ingredients";

        missing.textContent =
            "Missing: " +
            (recipe.missingIngredients.join(", ")
                || "None");

        const expiring =
            document.createElement("p");

        expiring.className =
            "expiring-ingredients";

        expiring.textContent =
            "Expiring soon: " +
            (recipe.expiringIngredients.join(", ")
                || "None");

        const link =
            document.createElement("a");

        link.className = "recipe-link";

        link.textContent = "Find Recipe";

        link.href = recipe.recipeUrl;

        link.target = "_blank";

        link.rel = "noopener noreferrer";

        const shoppingButton =
            document.createElement("button");

        shoppingButton.className =
            "shopping-add-button";

        shoppingButton.disabled =
            recipe.missingIngredients.length === 0;

        shoppingButton.textContent =
            shoppingButton.disabled
                ? "All Ingredients Available"
                : "Add Missing Ingredients";

        shoppingButton.onclick = () =>

            addMissingIngredients(
                recipe.missingIngredients
            );

        card.append(
            title,
            score,
            track,
            available,
            missing,
            expiring,
            link,
            shoppingButton
        );

        container.appendChild(card);
    });
}

// ==============================
// LOAD SHOPPING LIST
// ==============================

async function loadShoppingList() {

    try {

        shoppingItems = await request(SHOPPING_API);

        renderShoppingList();

    } catch (error) {

        showShoppingMessage(error.message);
    }
}

// ==============================
// DISPLAY SHOPPING LIST
// ==============================

function renderShoppingList() {

    const container = $("shoppingContainer");

    container.replaceChildren();

    shoppingItems.forEach(item => {

        const row =
            document.createElement("div");

        row.className = "shopping-item";

        if (item.purchased) {

            row.classList.add("purchased");
        }

        const checkbox =
            document.createElement("input");

        checkbox.type = "checkbox";

        checkbox.checked = item.purchased;

        checkbox.setAttribute(
            "aria-label",
            "Purchased: " + item.name
        );

        checkbox.onchange = () =>
            togglePurchased(item.id);

        const name =
            document.createElement("span");

        name.textContent = item.name;

        const removeButton =
            document.createElement("button");

        removeButton.textContent = "Remove";

        removeButton.className =
            "delete-button";

        removeButton.onclick = () =>
            removeShoppingItem(item.id);

        row.append(
            checkbox,
            name,
            removeButton
        );

        container.appendChild(row);
    });

    if (shoppingItems.length === 0) {

        container.textContent =
            "Your shopping list is empty.";
    }

    $("shoppingCount").textContent =
        shoppingItems.length + " items";

    $("purchasedCount").textContent =
        shoppingItems.filter(item =>
            item.purchased
        ).length + " purchased";
}

// ==============================
// ADD MISSING INGREDIENTS
// ==============================

async function addMissingIngredients(ingredients) {

    if (ingredients.length === 0) {
        return false;
    }

    try {

        shoppingItems = await request(
            SHOPPING_API,
            {
                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(ingredients)
            }
        );

        renderShoppingList();

        showPage("shopping");

        showShoppingMessage(
            "Shopping list updated successfully."
        );

        return true;

    } catch (error) {

        showPage("shopping");

        showShoppingMessage(error.message);

        return false;
    }
}

// ==============================
// MANUALLY ADD INGREDIENTS
// ==============================

$("shoppingForm").addEventListener(
    "submit", async event => {

        event.preventDefault();

        const name =
            $("shoppingInput").value.trim();

        if (!name) return;

        const success =
            await addMissingIngredients([name]);

        if (success) {

            $("shoppingInput").value = "";
        }
    }
);

// ==============================
// MARK INGREDIENT AS PURCHASED
// ==============================

async function togglePurchased(id) {

    try {

        await request(`${SHOPPING_API}/${id}`, {

            method: "PUT"
        });

        await loadShoppingList();

    } catch (error) {

        showShoppingMessage(error.message);

        await loadShoppingList();
    }
}

// ==============================
// REMOVE SHOPPING ITEM
// ==============================

async function removeShoppingItem(id) {

    try {

        await request(`${SHOPPING_API}/${id}`, {

            method: "DELETE"
        });

        await loadShoppingList();

        showShoppingMessage(
            "Ingredient removed."
        );

    } catch (error) {

        showShoppingMessage(error.message);
    }
}

// ==============================
// CLEAR SHOPPING LIST
// ==============================

async function clearShoppingList() {

    if (!confirm("Clear your entire shopping list?")) {

        return;
    }

    try {

        await request(SHOPPING_API, {

            method: "DELETE"
        });

        await loadShoppingList();

        showShoppingMessage(
            "Shopping list cleared."
        );

    } catch (error) {

        showShoppingMessage(error.message);
    }
}

function showShoppingMessage(message) {

    $("shoppingMessage").textContent = message;
}

// ==============================
// INITIALIZE FRIDGEIQ
// ==============================

$("currentDate").textContent =
    new Date().toLocaleDateString("en-US", {

        weekday: "long",

        month: "long",

        day: "numeric",

        year: "numeric"
    });

loadFoods();

loadShoppingList();

async function logout() {
    try {
        const response = await fetch('/api/csrf');

        if (!response.ok) {
            throw new Error('CSRF token unavailable');
        }

        const csrf = await response.json();

        const result = await fetch('/logout', {
            method: 'POST',
            headers: {
                [csrf.headerName]: csrf.token
            }
        });

        if (!result.ok) {
            throw new Error('Logout failed');
        }

        window.location.href = '/login.html?logout';

    } catch (error) {
        alert('Unable to log out. Please try again.');
    }
}

/* ==========================================
   CSP-COMPLIANT EVENT LISTENERS
   ========================================== */

document.addEventListener("DOMContentLoaded", () => {

    document.getElementById("logoutButton")
        ?.addEventListener("click", () => logout());

    document.getElementById("manageInventoryButton")
        ?.addEventListener("click", () => showPage("inventory"));

    document.getElementById("viewAlertsButton")
        ?.addEventListener("click", () => showPage("alerts"));

    document.getElementById("cancelFoodButton")
        ?.addEventListener("click", () => resetFoodForm());

    document.getElementById("refreshRecipesButton")
        ?.addEventListener("click", () => loadRecipes());

    document.getElementById("clearShoppingButton")
        ?.addEventListener("click", () => clearShoppingList());

});
