package com.ofos.business;

/**
 * Student: Hussain Ahmed Jasim
 * Student ID: 202307847
 * Use Case: UC-02 Browse/Search Restaurants
 */

import com.ofos.data.RestaurantRepository;
import com.ofos.model.Restaurant;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;

public class RestaurantService {

    private RestaurantRepository restaurantRepository;

    public RestaurantService(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    public List<Restaurant> browseOpenRestaurants() {
        return restaurantRepository.findAll()
                .stream()
                .filter(Restaurant::isOpen)
                .collect(Collectors.toList());
    }

    public List<Restaurant> searchRestaurants(String keyword) {

        if (keyword == null || keyword.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Search keyword cannot be empty.");
        }

        return restaurantRepository.searchByKeyword(keyword.trim());
    }

    public Restaurant getRestaurantById(String restaurantId) {

        if (restaurantId == null || restaurantId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Restaurant ID cannot be empty.");
        }

        Optional<Restaurant> found =
                restaurantRepository.findById(restaurantId.trim());

        if (found.isEmpty()) {
            throw new NoSuchElementException(
                    "No restaurant found with ID: " + restaurantId);
        }

        return found.get();
    }
}
