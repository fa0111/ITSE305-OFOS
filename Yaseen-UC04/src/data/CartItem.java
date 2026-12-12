package data;

/**
 * ============================================================
 * OFOS - Online Food Ordering System
 * UC-04: Add to Cart
 * Author: Yaseen Mohamed Mesbah (ITSE403)
 * ============================================================
 *
 * DATA LAYER - CartItem (Entity)
 *
 * One line in the customer's shopping cart: which item, its unit
 * price at the time it was added, and how many units were chosen.
 * Objects are immutable; changing the quantity returns a new CartItem.
 */
public class CartItem {

    private final String itemId;
    private final String name;
    private final double unitPrice;
    private final int quantity;

    /**
     * @param itemId    Item ID copied from the catalog (e.g. "I001")
     * @param name      Item name shown in the cart
     * @param unitPrice Price of one unit in BHD
     * @param quantity  Number of units in the cart (must be 1 or more)
     * @throws IllegalArgumentException if quantity is less than 1
     */
    public CartItem(String itemId, String name, double unitPrice, int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Cart quantity must be at least 1.");
        }
        this.itemId = itemId;
        this.name = name;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public String getItemId() { return itemId; }

    public String getName() { return name; }

    public double getUnitPrice() { return unitPrice; }

    public int getQuantity() { return quantity; }

    /**
     * @return unitPrice x quantity, rounded to 3 decimal places (fils)
     */
    public double getSubtotal() {
        return Math.round(unitPrice * quantity * 1000.0) / 1000.0;
    }

    /**
     * Returns a copy of this line with extra units added.
     *
     * @param extra Number of units to add
     * @return New CartItem with quantity + extra
     */
    public CartItem withAddedQuantity(int extra) {
        return new CartItem(itemId, name, unitPrice, quantity + extra);
    }

    @Override
    public String toString() {
        return String.format("%d x %s (%.3f BD)", quantity, name, getSubtotal());
    }
}
