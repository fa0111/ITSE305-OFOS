package data;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for data.CatalogRepository (UC-04 Add to Cart).
 * Author: Yaseen Mohamed Mesbah (ITSE403)
 * Checks the seeded data and lookups for valid, unknown, null and padded IDs.
 */
class CatalogRepositoryTest {

    private CatalogRepository catalog;

    @BeforeEach
    void setUp() {
        catalog = new CatalogRepository();
    }

    @Test
    void testSeed_ContainsTenItems() {
        assertEquals(10, catalog.size());
    }

    @Test
    void testFindById_ExistingItem_ReturnsItem() {
        CatalogItem item = catalog.findById("I001");

        assertNotNull(item);
        assertEquals("Pepperoni Pizza (Large)", item.getName());
        assertEquals(4.500, item.getUnitPrice(), 0.0001);
        assertEquals(15, item.getAvailableQuantity());
    }

    @Test
    void testFindById_UnknownId_ReturnsNull() {
        assertNull(catalog.findById("I999"));
    }

    @Test
    void testFindById_Null_ReturnsNullWithoutException() {
        assertNull(catalog.findById(null));
    }

    @Test
    void testFindById_IdWithSpaces_IsTrimmed() {
        assertNotNull(catalog.findById("  I004  "));
    }

    @Test
    void testExists_TrueForKnownAndFalseForUnknown() {
        assertTrue(catalog.exists("I009"));
        assertFalse(catalog.exists("I999"));
    }

    @Test
    void testOutOfStockItems_HaveZeroQuantity() {
        assertFalse(catalog.findById("I005").isInStock());   // Cheese Pasta
        assertFalse(catalog.findById("I010").isInStock());   // Salmon Nigiri
    }
}
