/*I added this as an example.*/
const restaurants = [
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
];

const form = document.getElementById("restaurantSearch");
const list = document.getElementById("restaurantList");
const count = document.getElementById("resultsCount");

const search = document.getElementById("searchName");
const province = document.getElementById("provinceFilter");
const city = document.getElementById("cityFilter");
const cuisine = document.getElementById("cuisineFilter");
const price = document.getElementById("priceFilter");
const rating = document.getElementById("ratingFilter");

const favouritesKey = "canadaEatsFavourites";

// Favourite Storage

function getFavourites() {
    try {
        const saved = localStorage.getItem(favouritesKey);
        const favourites = saved ? JSON.parse(saved) : [];

        return Array.isArray(favourites) ? favourites : [];
    } catch (error) {
        return [];
    }
}

function saveFavourites(favourites) {
    localStorage.setItem(
        favouritesKey,
        JSON.stringify(favourites)
    );
}

function isFavourite(id) {
    return getFavourites().some(
        restaurant => String(restaurant.id) === String(id)
    );
}

function toggleFavourite(restaurant) {
    const favourites = getFavourites();

    const exists = favourites.some(
        item => String(item.id) === String(restaurant.id)
    );

    if (exists) {
        const updated = favourites.filter(
            item => String(item.id) !== String(restaurant.id)
        );

        saveFavourites(updated);
    } else {
        favourites.push(restaurant);
        saveFavourites(favourites);
    }
}

// Filter Options

function addOption(select, value) {
    const option = document.createElement("option");
    option.value = value;
    option.textContent = value;
    select.appendChild(option);
}

function updateOptions() {
    const selectedCity = city.value;

    city.length = 1;

    const cities = restaurants
        .filter(restaurant =>
            !province.value ||
            restaurant.province === province.value
        )
        .map(restaurant => restaurant.city);

    [...new Set(cities)]
        .sort()
        .forEach(value => addOption(city, value));

    if (cities.includes(selectedCity)) {
        city.value = selectedCity;
    }
}

// Restaurant Cards

function createCard(restaurant) {
    const card = document.createElement("article");
    card.className = "restaurant-card";

    const title = document.createElement("h3");
    title.textContent = restaurant.name;

    const location = document.createElement("p");
    location.textContent =
        restaurant.city + ", " + restaurant.province;

    const type = document.createElement("p");
    type.textContent = "Type: " + restaurant.cuisine;

    const stars = document.createElement("p");
    stars.textContent =
        "Rating: " + (restaurant.rating ?? "Not available");

    const cost = document.createElement("p");
    cost.textContent = "Price: " +
        (restaurant.price
            ? "$".repeat(restaurant.price)
            : "Not available");

    const details = document.createElement("details");

    const summary = document.createElement("summary");
    summary.textContent = "View Details";

    const address = document.createElement("p");
    address.textContent =
        "Address: " + restaurant.address;

    details.append(summary, address);

    const favouriteButton = document.createElement("button");
    favouriteButton.className = "favourite-button";

    function updateFavouriteButton() {
        const saved = isFavourite(restaurant.id);

        favouriteButton.textContent = saved
            ? "♥ Saved to Favourites"
            : "♡ Add to Favourites";

        favouriteButton.classList.toggle("saved", saved);
        favouriteButton.setAttribute(
            "aria-pressed",
            String(saved)
        );
    }

    favouriteButton.addEventListener("click", () => {
        toggleFavourite(restaurant);
        updateFavouriteButton();
    });

    updateFavouriteButton();

    card.append(
        title,
        location,
        type,
        stars,
        cost,
        details,
        favouriteButton
    );

    return card;
}

// Display Restaurants

function displayRestaurants(results) {
    list.replaceChildren();

    count.textContent =
        results.length + " restaurant(s) found (sample data)";

    if (results.length === 0) {
        const message = document.createElement("p");
        message.textContent = "No matching restaurants found.";
        list.appendChild(message);
        return;
    }

    results.forEach(restaurant => {
        list.appendChild(createCard(restaurant));
    });
}

// Search and Filters

function filterRestaurants() {
    const keyword = search.value.toLowerCase().trim();

    const results = restaurants.filter(restaurant => {
        const matchesSearch =
            restaurant.name.toLowerCase().includes(keyword) ||
            restaurant.city.toLowerCase().includes(keyword);

        const matchesProvince =
            !province.value ||
            restaurant.province === province.value;

        const matchesCity =
            !city.value ||
            restaurant.city === city.value;

        const matchesCuisine =
            !cuisine.value ||
            restaurant.cuisine === cuisine.value;

        const matchesPrice =
            !price.value ||
            restaurant.price === Number(price.value);

        const matchesRating =
            !rating.value ||
            (restaurant.rating !== null &&
             restaurant.rating >= Number(rating.value));

        return (
            matchesSearch &&
            matchesProvince &&
            matchesCity &&
            matchesCuisine &&
            matchesPrice &&
            matchesRating
        );
    });

    displayRestaurants(results);
}

// Load Filter Menus

const cuisines = [
    ...new Set(restaurants.map(restaurant => restaurant.cuisine))
];

cuisines.sort().forEach(value => {
    addOption(cuisine, value);
});

// Filter Events

province.addEventListener("change", () => {
    updateOptions();
    filterRestaurants();
});

[city, cuisine, price, rating].forEach(select => {
    select.addEventListener("change", filterRestaurants);
});

form.addEventListener("submit", event => {
    event.preventDefault();
    filterRestaurants();
});

// Clear Filters

document.getElementById("clearFilters")
    .addEventListener("click", () => {
        form.reset();
        updateOptions();
        filterRestaurants();
    });


const urlParams = new URLSearchParams(window.location.search);
const searchTerm = urlParams.get("search");

if (searchTerm) {
    search.value = searchTerm;
}


// Load Restaurants

updateOptions();
filterRestaurants();
