package data;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for data.CatalogItem (UC-04 Add to Cart).
 * Author: Yaseen Mohamed Mesbah (ITSE403)
 * Covers the getters and the stock boundary of isInStock(): 0 vs 1 vs many.
 */
class CatalogItemTest {

    @Test
    void testConstructor_StoresAllFields() {
        CatalogItem item = new CatalogItem("I001", "R001", "Pepperoni Pizza (Large)", 4.500, 15);

        assertEquals("I001", item.getItemId());
        assertEquals("R001", item.getRestaurantId());
        assertEquals("Pepperoni Pizza (Large)", item.getName());
        assertEquals(4.500, item.getUnitPrice(), 0.0001);
        assertEquals(15, item.getAvailableQuantity());
    }

    @Test
    void testIsInStock_ManyUnits_ReturnsTrue() {
        assertTrue(new CatalogItem("I006", "R001", "Soft Drink (Can)", 0.400, 100).isInStock());
    }

    @Test
    void testIsInStock_OneUnit_BoundaryReturnsTrue() {
        assertTrue(new CatalogItem("X1", "R001", "Last Slice", 1.000, 1).isInStock());
    }

    @Test
    void testIsInStock_ZeroUnits_BoundaryReturnsFalse() {
        assertFalse(new CatalogItem("I005", "R001", "Cheese Pasta", 2.500, 0).isInStock());
    }

    @Test
    void testToString_ContainsIdNameAndPrice() {
        String text = new CatalogItem("I004", "R001", "Garlic Bread", 1.200, 30).toString();

        assertTrue(text.contains("I004"));
        assertTrue(text.contains("Garlic Bread"));
        assertTrue(text.contains("1.200"));
    }
}
