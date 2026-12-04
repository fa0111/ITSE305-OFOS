package com.ofos.business;

/**
 * Student: Hussain Ahmed Jasim
 * Student ID: 202307847
 * Use Case: UC-02 Browse/Search Restaurants
 * Test Class: RestaurantServiceTest — tests the Business Logic Layer
 */

import com.ofos.data.RestaurantRepository;
import com.ofos.model.Restaurant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.NoSuchElementException;
import static org.junit.jupiter.api.Assertions.*;

public class RestaurantServiceTest {

    private RestaurantService service;

    @BeforeEach
    public void setUp() {
        RestaurantRepository repository = new RestaurantRepository();
        service = new RestaurantService(repository);
    }

    @Test
    public void testBrowseOpenRestaurants_OnlyReturnsOpen() {
        List<Restaurant> results = service.browseOpenRestaurants();
        for (Restaurant r : results) {
            assertTrue(r.isOpen());
        }
    }

    @Test
    public void testBrowseOpenRestaurants_ReturnsCorrectCount() {
        List<Restaurant> results = service.browseOpenRestaurants();
        assertEquals(5, results.size());
    }

    @Test
    public void testSearchRestaurants_ValidKeyword_ReturnsResults() {
        List<Restaurant> results = service.searchRestaurants("Pizza");
        assertEquals(2, results.size());
    }

    @Test
    public void testSearchRestaurants_EmptyKeyword_ThrowsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.searchRestaurants(""));
        assertEquals("Search keyword cannot be empty.", ex.getMessage());
    }

    @Test
    public void testSearchRestaurants_NullKeyword_ThrowsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.searchRestaurants(null));
        assertEquals("Search keyword cannot be empty.", ex.getMessage());
    }

    @Test
    public void testSearchRestaurants_BlankKeyword_ThrowsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.searchRestaurants("   "));
        assertEquals("Search keyword cannot be empty.", ex.getMessage());
    }

    @Test
    public void testGetRestaurantById_ValidId_ReturnsCorrectRestaurant() {
        Restaurant r = service.getRestaurantById("R003");
        assertEquals("Burger Boutique", r.getName());
    }

    @Test
    public void testGetRestaurantById_InvalidId_ThrowsException() {
        NoSuchElementException ex = assertThrows(NoSuchElementException.class,
                () -> service.getRestaurantById("R999"));
        assertEquals("No restaurant found with ID: R999", ex.getMessage());
    }

    @Test
    public void testGetRestaurantById_EmptyId_ThrowsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.getRestaurantById(""));
        assertEquals("Restaurant ID cannot be empty.", ex.getMessage());
    }
}