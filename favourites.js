
const favouritesList = document.getElementById("favouritesList");
const favouritesCount = document.getElementById("favouritesCount");
const emptyFavourites = document.getElementById("emptyFavourites");

function getFavourites() {
    try {
        const saved = localStorage.getItem("canadaEatsFavourites");
        return saved ? JSON.parse(saved) : [];
    } catch (error) {
        return [];
    }
}

function saveFavourites(favourites) {
    localStorage.setItem(
        "canadaEatsFavourites",
        JSON.stringify(favourites)
    );
}

function removeFavourite(id) {
    const favourites = getFavourites();

    const updated = favourites.filter(
        restaurant => String(restaurant.id) !== String(id)
    );

    saveFavourites(updated);
    displayFavourites();
}

function displayFavourites() {
    const favourites = getFavourites();

    favouritesList.replaceChildren();

    favouritesCount.textContent =
        favourites.length + " saved restaurant(s)";

    emptyFavourites.hidden = favourites.length > 0;

    favourites.forEach(restaurant => {
        const card = document.createElement("div");
        card.className = "favourite-card";

        const name = document.createElement("h3");
        name.textContent = restaurant.name;

        const location = document.createElement("p");
        location.textContent =
            restaurant.city + ", " + restaurant.province;

        const cuisine = document.createElement("p");
        cuisine.textContent =
            "Type: " + restaurant.cuisine;

        const removeButton = document.createElement("button");
        removeButton.className = "remove-favourite";
        removeButton.textContent = "Remove from Favourites";

        removeButton.addEventListener("click", () => {
            removeFavourite(restaurant.id);
        });

        card.append(name, location, cuisine, removeButton);
        favouritesList.appendChild(card);
    });
}

displayFavourites();
