package data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * ============================================================
 * OFOS - Online Food Ordering System
 * UC-04: Add to Cart
 * Author: Yaseen Mohamed Mesbah (ITSE403)
 * ============================================================
 *
 * DATA LAYER - CartRepository
 *
 * Simulates the cart table of the database for one customer session.
 * Items are kept in the order they were first added (LinkedHashMap),
 * keyed by item ID so adding the same item again updates one line.
 */
public class CartRepository {

    // key = item ID, value = cart line
    private final Map<String, CartItem> cartData = new LinkedHashMap<>();

    /**
     * Inserts a new cart line or replaces the existing line for the same item.
     *
     * @param item The cart line to save (null is ignored)
     */
    public void save(CartItem item) {
        if (item == null) {
            return;
        }
        cartData.put(item.getItemId(), item);
    }

    /**
     * @param itemId The item ID
     * @return The cart line for this item, or null if it is not in the cart
     */
    public CartItem findByItemId(String itemId) {
        if (itemId == null) {
            return null;
        }
        return cartData.get(itemId);
    }

    /**
     * @param itemId The item ID
     * @return Units of this item already in the cart (0 if none)
     */
    public int getQuantityOf(String itemId) {
        CartItem line = findByItemId(itemId);
        return line == null ? 0 : line.getQuantity();
    }

    /**
     * Removes one item line from the cart.
     *
     * @param itemId The item ID
     * @return true if a line was removed
     */
    public boolean remove(String itemId) {
        if (itemId == null) {
            return false;
        }
        return cartData.remove(itemId) != null;
    }

    /**
     * @return Read-only copy of all cart lines, in the order added
     */
    public List<CartItem> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(cartData.values()));
    }

    /** Removes all items from the cart. */
    public void clearCart() {
        cartData.clear();
    }

    /** @return true if the cart has no items */
    public boolean isEmpty() {
        return cartData.isEmpty();
    }

    /** @return Number of different items (lines) in the cart */
    public int lineCount() {
        return cartData.size();
    }
}
