package com.ofos.business;

/**
 * Student: Hussain Ahmed Jasim
 * Student ID: 202307847
 * Use Case: UC-02 Browse/Search Restaurants
 * Test Class: UC02TestCasesTest — tests the UC-02 Excel test cases
 */

import com.ofos.data.RestaurantRepository;
import com.ofos.model.Restaurant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import java.util.List;
import java.util.NoSuchElementException;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("UC-02 Browse/Search Restaurants - Test Cases")
@TestMethodOrder(MethodOrderer.MethodName.class)
public class UC02TestCasesTest {

    private RestaurantService service;

    @BeforeEach
    public void setUp() {
        RestaurantRepository repository = new RestaurantRepository();
        service = new RestaurantService(repository);
    }

    @Test
    @DisplayName("TC_UC02_01 - Browse shows only open restaurants")
    public void tc01_browseOnlyOpen() {
        List<Restaurant> results = service.browseOpenRestaurants();
        assertNotNull(results);
        assertEquals(5, results.size());

        for (Restaurant r : results) {
            assertTrue(r.isOpen());
            // R004 and R007 are closed
            assertNotEquals("R004", r.getRestaurantId());
            assertNotEquals("R007", r.getRestaurantId());
        }
    }

    @Test
    @DisplayName("TC_UC02_02 - Search by valid keyword")
    public void tc02_searchValidKeyword() {
        List<Restaurant> pizza = service.searchRestaurants("Pizza");
        assertEquals(2, pizza.size());
        assertEquals("R001", pizza.get(0).getRestaurantId());
        assertEquals("R002", pizza.get(1).getRestaurantId());

        // matches by category
        List<Restaurant> burgers = service.searchRestaurants("Burgers");
        assertEquals(2, burgers.size());
        assertEquals("R003", burgers.get(0).getRestaurantId());
        assertEquals("R006", burgers.get(1).getRestaurantId());
    }

    @Test
    @DisplayName("TC_UC02_03 - Search ignores case and spaces")
    public void tc03_searchIgnoresCaseAndSpaces() {
        List<Restaurant> mixedCase = service.searchRestaurants("pIzZa");
        assertEquals(2, mixedCase.size());
        assertEquals("R001", mixedCase.get(0).getRestaurantId());
        assertEquals("R002", mixedCase.get(1).getRestaurantId());

        List<Restaurant> withSpaces = service.searchRestaurants("  Pizza  ");
        assertEquals(2, withSpaces.size());
        assertEquals("R001", withSpaces.get(0).getRestaurantId());
        assertEquals("R002", withSpaces.get(1).getRestaurantId());

        // should give the same result as a normal search
        List<Restaurant> normal = service.searchRestaurants("Pizza");
        assertEquals(normal.size(), mixedCase.size());
        assertEquals(normal.size(), withSpaces.size());
    }

    @Test
    @DisplayName("TC_UC02_04 - Search with no match")
    public void tc04_searchNoMatch() {
        List<Restaurant> results = service.searchRestaurants("Tacos");
        assertNotNull(results);
        assertEquals(0, results.size());
    }

    @Test
    @DisplayName("TC_UC02_05 - Search with invalid keyword")
    public void tc05_searchInvalidKeyword() {
        IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class,
                () -> service.searchRestaurants(null));
        assertEquals("Search keyword cannot be empty.", ex1.getMessage());

        IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class,
                () -> service.searchRestaurants(""));
        assertEquals("Search keyword cannot be empty.", ex2.getMessage());

        // only spaces
        IllegalArgumentException ex3 = assertThrows(IllegalArgumentException.class,
                () -> service.searchRestaurants("   "));
        assertEquals("Search keyword cannot be empty.", ex3.getMessage());
    }

    @Test
    @DisplayName("TC_UC02_06 - Get restaurant by valid ID")
    public void tc06_getByValidId() {
        // first and last id
        Restaurant first = service.getRestaurantById("R001");
        assertEquals("Pizza Hut", first.getName());

        Restaurant last = service.getRestaurantById("R007");
        assertEquals("Noodle Bar", last.getName());

        Restaurant trimmed = service.getRestaurantById(" R003 ");
        assertEquals("R003", trimmed.getRestaurantId());
        assertEquals("Burger Boutique", trimmed.getName());
    }

    @Test
    @DisplayName("TC_UC02_07 - Get restaurant by unknown ID")
    public void tc07_getByUnknownId() {
        // R000 and R008 are just outside the range
        NoSuchElementException ex1 = assertThrows(NoSuchElementException.class,
                () -> service.getRestaurantById("R000"));
        assertEquals("No restaurant found with ID: R000", ex1.getMessage());

        NoSuchElementException ex2 = assertThrows(NoSuchElementException.class,
                () -> service.getRestaurantById("R008"));
        assertEquals("No restaurant found with ID: R008", ex2.getMessage());

        NoSuchElementException ex3 = assertThrows(NoSuchElementException.class,
                () -> service.getRestaurantById("R999"));
        assertEquals("No restaurant found with ID: R999", ex3.getMessage());

        // ids are case sensitive
        NoSuchElementException ex4 = assertThrows(NoSuchElementException.class,
                () -> service.getRestaurantById("r003"));
        assertEquals("No restaurant found with ID: r003", ex4.getMessage());
    }

    @Test
    @DisplayName("TC_UC02_08 - Get restaurant by invalid ID")
    public void tc08_getByInvalidId() {
        IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class,
                () -> service.getRestaurantById(null));
        assertEquals("Restaurant ID cannot be empty.", ex1.getMessage());

        IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class,
                () -> service.getRestaurantById(""));
        assertEquals("Restaurant ID cannot be empty.", ex2.getMessage());

        IllegalArgumentException ex3 = assertThrows(IllegalArgumentException.class,
                () -> service.getRestaurantById("   "));
        assertEquals("Restaurant ID cannot be empty.", ex3.getMessage());
    }
}
