package com.canadaeats;
import java.util.ArrayList;
import java.util.List;
import java.until.Map;

public class RestaurantFilter{
    PublicList<Map<String, String>> filterRestaurants(
        List<Map<String, String>> restaurants,
        String search,
        String province,
        String city,
        String restaurantType){
           List<Map<String, String>> results = new ArrayList<>();

        for (Map<String, String> restaurant : restaurants) {

            String name = restaurant.getOrDefault("Business_Name", "");
            String restaurantCity = restaurant.getOrDefault("City", "");
            String restaurantProvince = restaurant.getOrDefault("State", "");
            String sector = restaurant.getOrDefault("Business_Sector", "");
            String subsector = restaurant.getOrDefault("Business_Subsector", "");

            boolean matchesSearch =
                    isEmpty(search)
                    || contains(name, search)
                    || contains(restaurantCity, search);

            boolean matchesProvince =
                    isEmpty(province)
                    || restaurantProvince.equalsIgnoreCase(province);

            boolean matchesCity =
                    isEmpty(city)
                    || restaurantCity.equalsIgnoreCase(city);

            boolean matchesType =
                    isEmpty(restaurantType)
                    || contains(sector, restaurantType)
                    || contains(subsector, restaurantType);

            if (matchesSearch
                    && matchesProvince
                    && matchesCity
                    && matchesType) {

                results.add(restaurant);
            }
        }

        return results;
    }

    private boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    private boolean contains(String text, String search) {
        return text != null
                && search != null
                && text.toLowerCase().contains(
                        search.trim().toLowerCase()
                );
    }