/*I added this as an example.
const restaurants =
[
    {
        id: "sample-1",
        name: "Sample Indian Restaurant",
        city: "Ottawa",
        province: "ON",
        cuisine: "Indian",
        price: null,
        rating: null,
        address: "Address unavailable"
    },
    {
        id: "sample-2",
        name: "Sample Italian Restaurant",
        city: "Toronto",
        province: "ON",
        cuisine: "Italian",
        price: null,
        rating: null,
        address: "Address unavailable"
    },
    {
        id: "sample-3",
        name: "Sample Pizza Restaurant",
        city: "Vancouver",
        province: "BC",
        cuisine: "Pizza",
        price: null,
        rating: null,
        address: "Address unavailable"
    }
]; */


const API_BASE = "/api";
const PAGE_SIZE = 30;

// Authentication and Favourites

const savedFavouriteIds = new Set();
let isLoggedIn = false;

async function loadFavouriteState() {
    const sessionResponse = await fetch("/api/me", {
        credentials: "same-origin",
        cache: "no-store"
    });

    if (sessionResponse.status === 401) {
        isLoggedIn = false;
        savedFavouriteIds.clear();
        return;
    }

    if (!sessionResponse.ok) {
        throw new Error(
            "Unable to check login session (HTTP " +
            sessionResponse.status + ")."
        );
    }

    const session = await sessionResponse.json();

    isLoggedIn = session.authenticated === true;
    savedFavouriteIds.clear();

    if (isLoggedIn) {
        const response = await fetch("/api/favourites", {
            credentials: "same-origin",
            cache: "no-store"
        });

        if (!response.ok) {
            throw new Error(
                "Unable to load Favourites (HTTP " +
                response.status + ")."
            );
        }

        const favourites = await response.json();

        favourites.forEach(restaurant => {
            savedFavouriteIds.add(String(restaurant.id));
        });
    }
}

// Page Elements

const form = document.getElementById("restaurantSearch");
const list = document.getElementById("restaurantList");
const count = document.getElementById("resultsCount");

const search = document.getElementById("searchName");
const province = document.getElementById("provinceFilter");
const city = document.getElementById("cityFilter");
const cuisine = document.getElementById("cuisineFilter");
const price = document.getElementById("priceFilter");
const rating = document.getElementById("ratingFilter");
const clearButton = document.getElementById("clearFilters");

let statusMessage = document.getElementById("requestStatus");

if (!statusMessage) {
    statusMessage = document.createElement("p");
    statusMessage.id = "requestStatus";
    statusMessage.setAttribute("role", "status");
    statusMessage.setAttribute("aria-live", "polite");
    list.before(statusMessage);
}

let currentPage = 1;
let pendingRequest = null;

const provinceNames = {
    AB: "Alberta",
    BC: "British Columbia",
    MB: "Manitoba",
    NB: "New Brunswick",
    NL: "Newfoundland and Labrador",
    NS: "Nova Scotia",
    NT: "Northwest Territories",
    NU: "Nunavut",
    ON: "Ontario",
    PE: "Prince Edward Island",
    QC: "Quebec",
    SK: "Saskatchewan",
    YT: "Yukon"
};

// API Requests

async function getJSON(path, signal) {
    const response = await fetch(API_BASE + path, {
        method: "GET",
        headers: {
            "Accept": "application/json"
        },
        credentials: "same-origin",
        signal
    });

    if (!response.ok) {
        throw new Error(
            "Unable to load database results (HTTP " +
            response.status + ")."
        );
    }

    return response.json();
}

function showStatus(message, isError = false) {
    statusMessage.textContent = message;
    statusMessage.className = isError ? "error-message" : "";
}

// Filter Menus

function fillOptions(select, values, emptyLabel, labels = {}) {
    const previous = select.value;

    select.replaceChildren(new Option(emptyLabel, ""));

    for (const value of [...new Set(values)].sort()) {
        if (
            typeof value === "string" &&
            value.trim() &&
            value !== ".."
        ) {
            select.add(
                new Option(labels[value] || value, value)
            );
        }
    }

    if (values.includes(previous)) {
        select.value = previous;
    }
}

async function loadCities() {
    const params = new URLSearchParams();

    if (province.value) {
        params.set("province", province.value);
    }

    const cities = await getJSON(
        "/cities?" + params.toString()
    );

    fillOptions(city, cities, "All Cities");
}

async function loadFilterOptions() {
    const [provinces, restaurantTypes] = await Promise.all([
        getJSON("/provinces"),
        getJSON("/types")
    ]);

    fillOptions(
        province,
        provinces,
        "All Provinces and Territories",
        provinceNames
    );

    fillOptions(
        cuisine,
        restaurantTypes,
        "All Restaurant Types"
    );

    await loadCities();
}

// Price and Rating Filters

for (const select of [price, rating]) {
    if (select) {
        select.value = "";
        select.disabled = true;
        select.title = "Not available in the current database";
    }
}

// Restaurant Cards

function textElement(tag, content, className = "") {
    const element = document.createElement(tag);
    element.textContent = content;

    if (className) {
        element.className = className;
    }

    return element;
}

function createCard(restaurant) {
    const card = document.createElement("article");
    card.className = "restaurant-card";

    const title = textElement(
        "h3",
        restaurant.name || "Unnamed Restaurant"
    );

    const location = [
        restaurant.city,
        restaurant.province
    ]
        .filter(value => value && value !== "..")
        .join(", ");

    card.append(title);

    card.append(
        textElement(
            "p",
            location || "Location unavailable"
        )
    );

    if (
        restaurant.address &&
        restaurant.address !== ".."
    ) {
        card.append(
            textElement(
                "p",
                "Address: " + restaurant.address
            )
        );
    }

    if (
        restaurant.type &&
        restaurant.type !== ".."
    ) {
        card.append(
            textElement(
                "p",
                "Type: " + restaurant.type
            )
        );
    }

    if (
        restaurant.businessSector &&
        restaurant.businessSector !== ".."
    ) {
        card.append(
            textElement(
                "p",
                "Description: " + restaurant.businessSector
            )
        );
    }

    
// Restaurant Details and Reviews

const details = document.createElement("details");

const summary = textElement(
    "summary",
    "View Details and Reviews"
);

details.append(summary);

const detailsContent = document.createElement("div");

if (restaurant.postalCode && restaurant.postalCode !== "..") {
    detailsContent.append(
        textElement("p", "Postal Code: " + restaurant.postalCode)
    );
}

if (restaurant.businessSubsector &&
        restaurant.businessSubsector !== "..") {
    detailsContent.append(
        textElement("p", "Subsector: " + restaurant.businessSubsector)
    );
}

detailsContent.append(
    textElement("h4", "Customer Reviews")
);

const reviewList = document.createElement("div");
const reviewMessage = document.createElement("p");

reviewMessage.setAttribute("role", "status");

detailsContent.append(reviewList);

// Send review changes to Java
async function sendReview(method, values) {

    const response = await fetch("/api/reviews", {
        method: method,
        headers: {
            "Content-Type": "application/x-www-form-urlencoded"
        },
        credentials: "same-origin",
        body: new URLSearchParams(values)
    });

    if (response.status === 401) {
        window.location.href = "login.html";
        return false;
    }

    if (!response.ok) {
        const error = await response.json().catch(() => ({}));

        throw new Error(
            error.error || "Unable to update review."
        );
    }

    return true;
}

// Display reviews from Oracle
async function loadReviews() {

    reviewList.replaceChildren(
        textElement("p", "Loading reviews...")
    );

    try {
        const reviews = await getJSON(
            "/reviews?businessId=" +
            encodeURIComponent(restaurant.id)
        );

        reviewList.replaceChildren();

        if (reviews.length === 0) {
            reviewList.append(
                textElement("p", "No reviews yet.")
            );
        }

        reviews.forEach(review => {

            const reviewCard = document.createElement("div");
            reviewCard.className = "review-card";

            const username = textElement(
                "strong",
                review.username || "User"
            );

            const reviewText = textElement(
                "p",
                review.text || ""
            );

            reviewCard.append(username, reviewText);

            // Only the review owner gets these buttons
            if (review.canManage) {

                const editButton = document.createElement("button");
                editButton.type = "button";
                editButton.textContent = "Edit Review";

                editButton.addEventListener("click", async () => {

                    const updatedText = prompt(
                        "Edit your review:",
                        review.text || ""
                    );

                    if (updatedText === null) return;

                    try {
                        const saved = await sendReview("PUT", {
                            reviewId: review.id,
                            reviewText: updatedText
                        });

                        if (saved) {
                            await loadReviews();
                            reviewMessage.textContent =
                                "Review updated successfully.";
                        }
                    } catch (error) {
                        reviewMessage.textContent = error.message;
                    }
                });

                const deleteButton = document.createElement("button");
                deleteButton.type = "button";
                deleteButton.textContent = "Delete Review";

                deleteButton.addEventListener("click", async () => {

                    if (!confirm("Delete this review?")) return;

                    try {
                        const deleted = await sendReview("DELETE", {
                            reviewId: review.id
                        });

                        if (deleted) {
                            await loadReviews();
                            reviewMessage.textContent =
                                "Review deleted successfully.";
                        }
                    } catch (error) {
                        reviewMessage.textContent = error.message;
                    }
                });

                reviewCard.append(editButton, deleteButton);
            }

            reviewList.append(reviewCard);
        });

    } catch (error) {
        reviewList.textContent =
            "Unable to load reviews: " + error.message;
    }
}

// Review submission form
if (isLoggedIn) {

    const reviewForm = document.createElement("form");

    const reviewTextarea = document.createElement("textarea");
    reviewTextarea.placeholder = "Write your review...";
    reviewTextarea.maxLength = 4000;
    reviewTextarea.required = true;
    reviewTextarea.rows = 4;

    const submitButton = document.createElement("button");
    submitButton.type = "submit";
    submitButton.textContent = "Submit Review";

    reviewForm.append(reviewTextarea, submitButton);

    reviewForm.addEventListener("submit", async event => {
        event.preventDefault();

        submitButton.disabled = true;
        reviewMessage.textContent = "";

        try {
            const saved = await sendReview("POST", {
                businessId: String(restaurant.id),
                reviewText: reviewTextarea.value
            });

            if (saved) {
                reviewTextarea.value = "";
                await loadReviews();

                reviewMessage.textContent =
                    "Review submitted successfully.";
            }

        } catch (error) {
            reviewMessage.textContent = error.message;

        } finally {
            submitButton.disabled = false;
        }
    });

    detailsContent.append(reviewForm);

} else {

    const loginLink = document.createElement("a");
    loginLink.href = "login.html";
    loginLink.textContent = "Log in to write a review";

    detailsContent.append(loginLink);
}

detailsContent.append(reviewMessage);
details.append(detailsContent);

details.addEventListener("toggle", () => {
    if (details.open) {
        loadReviews();
    }
});

card.append(details);


    // Favourites

    const favouriteButton = document.createElement("button");

    favouriteButton.type = "button";
    favouriteButton.className = "browse-button";

    const businessId = String(restaurant.id);

    function updateFavouriteButton() {
        if (!isLoggedIn) {
            favouriteButton.textContent =
                "Log in to save to Favourites";
        } else if (savedFavouriteIds.has(businessId)) {
            favouriteButton.textContent =
                "♥ Remove from Favourites";
        } else {
            favouriteButton.textContent =
                "♡ Add to Favourites";
        }

        favouriteButton.setAttribute(
            "aria-pressed",
            String(
                isLoggedIn &&
                savedFavouriteIds.has(businessId)
            )
        );
    }

    updateFavouriteButton();

    favouriteButton.addEventListener("click", async () => {
        favouriteButton.disabled = true;

        try {
            // Check the current login session
            const sessionResponse = await fetch("/api/me", {
                credentials: "same-origin",
                cache: "no-store"
            });

            if (sessionResponse.status === 401) {
                isLoggedIn = false;
                window.location.href = "login.html";
                return;
            }

            if (!sessionResponse.ok) {
                throw new Error(
                    "Could not verify login. Please try again."
                );
            }

            const session = await sessionResponse.json();

            if (session.authenticated !== true) {
                isLoggedIn = false;
                window.location.href = "login.html";
                return;
            }

            isLoggedIn = true;

            const alreadySaved =
                savedFavouriteIds.has(businessId);

            // Save or remove restaurant
            const response = await fetch("/api/favourites", {
                method: alreadySaved ? "DELETE" : "POST",
                credentials: "same-origin",
                headers: {
                    "Content-Type":
                        "application/x-www-form-urlencoded"
                },
                body: new URLSearchParams({
                    businessId: businessId
                })
            });

            if (response.status === 401) {
                isLoggedIn = false;
                window.location.href = "login.html";
                return;
            }

            if (!response.ok) {
                let errorMessage =
                    "Unable to update Favourites (HTTP " +
                    response.status + ").";

                try {
                    const errorData = await response.json();

                    if (errorData.error) {
                        errorMessage = errorData.error;
                    }
                } catch (error) {
                    // Keep the HTTP status message
                }

                throw new Error(errorMessage);
            }

            // Update saved restaurants
            if (alreadySaved) {
                savedFavouriteIds.delete(businessId);
            } else {
                savedFavouriteIds.add(businessId);
            }

            updateFavouriteButton();

            showStatus(
                alreadySaved
                    ? "Restaurant removed from Favourites."
                    : "Restaurant saved to Favourites."
            );

        } catch (error) {
            showStatus(error.message, true);

        } finally {
            favouriteButton.disabled = false;
            updateFavouriteButton();
        }
    });

    card.append(favouriteButton);

    return card;
}

// Restaurant Results

const pagination = document.createElement("div");

pagination.className = "filter-buttons";
list.after(pagination);

function drawPagination(resultCount) {
    pagination.replaceChildren();

    if (currentPage > 1) {
        const previousButton =
            document.createElement("button");

        previousButton.type = "button";
        previousButton.textContent = "Previous Page";

        previousButton.addEventListener("click", () => {
            currentPage--;
            loadRestaurants();
        });

        pagination.append(previousButton);
    }

    if (resultCount === PAGE_SIZE) {
        const nextButton =
            document.createElement("button");

        nextButton.type = "button";
        nextButton.textContent = "Next Page";

        nextButton.addEventListener("click", () => {
            currentPage++;
            loadRestaurants();
        });

        pagination.append(nextButton);
    }
}

async function loadRestaurants() {
    if (pendingRequest) {
        pendingRequest.abort();
    }

    pendingRequest = new AbortController();

    const signal = pendingRequest.signal;

    const params = new URLSearchParams();

    if (search.value.trim()) {
        params.set("search", search.value.trim());
    }

    if (province.value) {
        params.set("province", province.value);
    }

    if (city.value) {
        params.set("city", city.value);
    }

    if (cuisine.value) {
        params.set("type", cuisine.value);
    }

    params.set("limit", String(PAGE_SIZE));
    params.set("page", String(currentPage));

    list.replaceChildren();
    pagination.replaceChildren();
    count.textContent = "";

    showStatus("Loading restaurants from the database...");

    try {
        const restaurants = await getJSON(
            "/restaurants?" + params.toString(),
            signal
        );

        if (signal.aborted) {
            return;
        }

        showStatus("");

        count.textContent =
            "Showing " + restaurants.length +
            " restaurant(s) - Page " + currentPage;

        if (restaurants.length === 0) {
            list.append(
                textElement(
                    "p",
                    "No matching restaurants found."
                )
            );
        } else {
            restaurants.forEach(restaurant => {
                list.append(createCard(restaurant));
            });
        }

        drawPagination(restaurants.length);

    } catch (error) {
        if (error.name !== "AbortError") {
            showStatus(
                error.message +
                " Make sure the Java backend and Oracle database are running.",
                true
            );
        }
    }
}

// Search and Filter Events

form.addEventListener("submit", event => {
    event.preventDefault();

    currentPage = 1;
    loadRestaurants();
});

province.addEventListener("change", async () => {
    currentPage = 1;
    city.value = "";

    try {
        await loadCities();
        showStatus("");
    } catch (error) {
        showStatus(error.message, true);
    }

    loadRestaurants();
});

[city, cuisine].forEach(select => {
    select.addEventListener("change", () => {
        currentPage = 1;
        loadRestaurants();
    });
});

// Clear Filters

clearButton.addEventListener("click", async () => {
    form.reset();
    currentPage = 1;

    try {
        await loadCities();
    } catch (error) {
        showStatus(error.message, true);
    }

    loadRestaurants();
});

// Load Restaurants

(async function initialize() {
    const searchTerm = new URLSearchParams(
        window.location.search
    ).get("search");

    if (searchTerm) {
        search.value = searchTerm;
    }

    try {
        await loadFavouriteState();
    } catch (error) {
        console.error("Favourites status:", error);
    }

    try {
        await loadFilterOptions();
    } catch (error) {
        showStatus(
            "Unable to load filter options: " + error.message,
            true
        );
    }

    await loadRestaurants();
})();
