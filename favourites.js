
const favouritesList = document.getElementById("favouritesList");
const favouritesCount = document.getElementById("favouritesCount");
const emptyFavourites = document.getElementById("emptyFavourites");

// Load saved restaurants from Oracle
async function displayFavourites() {
    favouritesList.replaceChildren();
    emptyFavourites.hidden = true;
    favouritesCount.textContent = "Loading favourites...";

    try {
        const response = await fetch("/api/favourites", {
            method: "GET",
            credentials: "same-origin",
            cache: "no-store"
        });

        // Visitors must log in
        if (response.status === 401) {
            window.location.href = "login.html";
            return;
        }

        if (!response.ok) {
            throw new Error(
                "Unable to load Favourites (HTTP " +
                response.status + ")."
            );
        }

        const favourites = await response.json();

        favouritesCount.textContent =
            favourites.length + " saved restaurant(s)";

        emptyFavourites.hidden = favourites.length > 0;

        favourites.forEach(restaurant => {
            const card = document.createElement("div");
            card.className = "favourite-card";

            const name = document.createElement("h3");
            name.textContent =
                restaurant.name || "Unnamed Restaurant";

            const location = document.createElement("p");
            location.textContent = [
                restaurant.city,
                restaurant.province
            ].filter(Boolean).join(", ");

            const type = document.createElement("p");
            type.textContent =
                "Type: " + (restaurant.type || "Unavailable");

            const removeButton = document.createElement("button");
            removeButton.type = "button";
            removeButton.className = "remove-favourite";
            removeButton.textContent = "Remove from Favourites";

            removeButton.addEventListener("click", async () => {
                removeButton.disabled = true;

                try {
                    const result = await fetch("/api/favourites", {
                        method: "DELETE",
                        credentials: "same-origin",
                        headers: {
                            "Content-Type":
                                "application/x-www-form-urlencoded"
                        },
                        body: new URLSearchParams({
                            businessId: String(restaurant.id)
                        })
                    });

                    if (result.status === 401) {
                        window.location.href = "login.html";
                        return;
                    }

                    if (!result.ok) {
                        throw new Error(
                            "Unable to remove restaurant (HTTP " +
                            result.status + ")."
                        );
                    }

                    // Refresh favourites from Oracle
                    await displayFavourites();

                } catch (error) {
                    console.error(error);
                    alert(error.message);
                    removeButton.disabled = false;
                }
            });

            card.append(
                name,
                location,
                type,
                removeButton
            );

            favouritesList.appendChild(card);
        });

    } catch (error) {
        console.error("Favourites error:", error);

        favouritesCount.textContent =
            "Unable to load saved restaurants.";

        const message = document.createElement("p");
        message.className = "error-message";
        message.textContent = error.message;

        favouritesList.appendChild(message);
    }
}

// Load favourites when the page opens
displayFavourites();
