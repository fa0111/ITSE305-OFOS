package data;

/**
 * ============================================================
 * OFOS - Online Food Ordering System
 * UC-04: Add to Cart
 * Author: Yaseen Mohamed Mesbah (ITSE403)
 * ============================================================
 *
 * DATA LAYER - CatalogItem (Entity)
 *
 * Represents one orderable dish as stored in the restaurant menu
 * database (same item IDs, prices and stock as UC-03 View Menus).
 * The cart uses it to check that an item exists, read its price
 * in Bahraini Dinars (BHD) and check how many units are in stock.
 */
public class CatalogItem {

    private final String itemId;
    private final String restaurantId;
    private final String name;
    private final double unitPrice;
    private final int availableQuantity;

    /**
     * @param itemId            Unique item ID (e.g. "I001")
     * @param restaurantId      Restaurant that sells the item (e.g. "R001")
     * @param name              Display name of the dish
     * @param unitPrice         Price of one unit in BHD
     * @param availableQuantity Units currently in stock (0 = out of stock)
     */
    public CatalogItem(String itemId, String restaurantId, String name,
                       double unitPrice, int availableQuantity) {
        this.itemId = itemId;
        this.restaurantId = restaurantId;
        this.name = name;
        this.unitPrice = unitPrice;
        this.availableQuantity = availableQuantity;
    }

    public String getItemId() { return itemId; }

    public String getRestaurantId() { return restaurantId; }

    public String getName() { return name; }

    public double getUnitPrice() { return unitPrice; }

    public int getAvailableQuantity() { return availableQuantity; }

    /**
     * An item can be added to the cart only if at least one unit is in stock.
     *
     * @return true when availableQuantity is greater than 0
     */
    public boolean isInStock() {
        return availableQuantity > 0;
    }

    @Override
    public String toString() {
        return String.format("CatalogItem[%s, %s, %.3f BD, stock=%d]",
                itemId, name, unitPrice, availableQuantity);
    }
}
