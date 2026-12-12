package data;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * ============================================================
 * OFOS - Online Food Ordering System
 * UC-04: Add to Cart
 * Author: Yaseen Mohamed Mesbah (ITSE403)
 * ============================================================
 *
 * DATA LAYER - CatalogRepository
 *
 * Simulates the menu-item table of the database with an in-memory map.
 * It is seeded with the same items, prices (BHD) and stock levels used
 * in UC-03 View Menus, so both use cases work on the same data:
 *   R001 Pizza Hut  : I001 - I006  (I005 Cheese Pasta is out of stock)
 *   R002 Burger Lab : I007 - I009
 *   R003 Sushi Bay  : I010         (out of stock)
 */
public class CatalogRepository {

    private final Map<String, CatalogItem> items = new LinkedHashMap<>();

    /** Creates the repository with the default sample data. */
    public CatalogRepository() {
        seed();
    }

    /**
     * Finds an item by its ID.
     *
     * @param itemId The item ID (e.g. "I001")
     * @return The CatalogItem, or null if the ID is null or not found
     */
    public CatalogItem findById(String itemId) {
        if (itemId == null) {
            return null;
        }
        return items.get(itemId.trim());
    }

    /**
     * @param itemId The item ID
     * @return true if the item exists in the catalog
     */
    public boolean exists(String itemId) {
        return findById(itemId) != null;
    }

    /** @return Number of items in the catalog */
    public int size() {
        return items.size();
    }

    private void add(CatalogItem item) {
        items.put(item.getItemId(), item);
    }

    private void seed() {
        // Restaurant R001 - Pizza Hut
        add(new CatalogItem("I001", "R001", "Pepperoni Pizza (Large)", 4.500, 15));
        add(new CatalogItem("I002", "R001", "Margherita Pizza (Medium)", 3.200, 20));
        add(new CatalogItem("I003", "R001", "BBQ Chicken Pizza (Large)", 4.800, 10));
        add(new CatalogItem("I004", "R001", "Garlic Bread", 1.200, 30));
        add(new CatalogItem("I005", "R001", "Cheese Pasta", 2.500, 0));   // out of stock
        add(new CatalogItem("I006", "R001", "Soft Drink (Can)", 0.400, 100));

        // Restaurant R002 - Burger Lab
        add(new CatalogItem("I007", "R002", "Classic Smash Burger", 3.900, 25));
        add(new CatalogItem("I008", "R002", "Crispy Chicken Sandwich", 3.500, 18));
        add(new CatalogItem("I009", "R002", "Truffle Fries", 1.800, 40));

        // Restaurant R003 - Sushi Bay
        add(new CatalogItem("I010", "R003", "Salmon Nigiri", 5.500, 0));   // out of stock
    }
}
