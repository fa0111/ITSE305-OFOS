package business;

import data.CartItem;
import data.CartRepository;
import data.CatalogItem;
import data.CatalogRepository;

import java.util.List;

/**
 * ============================================================
 * OFOS - Online Food Ordering System
 * UC-04: Add to Cart
 * Author: Yaseen Mohamed Mesbah (ITSE403)
 * ============================================================
 *
 * BUSINESS LAYER - CartService
 *
 * Implements the business logic of UC-04: the customer selects an item
 * from a menu, enters a quantity and the system adds it to the cart.
 *
 * Business rules enforced by addToCart():
 *   BR1 - An item must be selected (item ID not null or blank)
 *   BR2 - The item must exist on the menu (catalog)
 *   BR3 - Quantity must be between 1 and MAX_QTY_PER_ITEM (20)
 *   BR4 - The item must be in stock (available quantity > 0)
 *   BR5 - Quantity already in the cart + new quantity must not exceed
 *         the stock or MAX_QTY_PER_ITEM
 * If the item is already in the cart, the quantities are merged into one line.
 *
 * The repositories are passed in through the constructor (dependency
 * injection) so the class can be tested with fresh data in each test.
 */
public class CartService {

    /** Maximum units of one item allowed in the cart. */
    public static final int MAX_QTY_PER_ITEM = 20;

    public static final String MSG_NO_ITEM =
            "No item selected. Please select an item from the menu first.";
    public static final String MSG_NOT_FOUND =
            "Item not found on the menu.";
    public static final String MSG_BAD_QTY =
            "Quantity must be between 1 and " + MAX_QTY_PER_ITEM + ".";
    public static final String MSG_CART_CLEARED = "Cart cleared.";

    private final CartRepository cartRepo;
    private final CatalogRepository catalogRepo;

    /**
     * @param cartRepo    Data access for the customer's cart
     * @param catalogRepo Data access for menu items, prices and stock
     */
    public CartService(CartRepository cartRepo, CatalogRepository catalogRepo) {
        this.cartRepo = cartRepo;
        this.catalogRepo = catalogRepo;
    }

    /** Convenience constructor with new repositories and the sample data. */
    public CartService() {
        this(new CartRepository(), new CatalogRepository());
    }

    /**
     * Core UC-04 operation: adds an item to the cart after checking BR1-BR5.
     *
     * @param itemId   ID of the selected item (e.g. "I001")
     * @param quantity Number of units to add
     * @return CartResult with success flag and the message to show
     */
    public CartResult addToCart(String itemId, int quantity) {

        // BR1 - an item must be selected
        if (itemId == null || itemId.trim().isEmpty()) {
            return CartResult.failure(MSG_NO_ITEM);
        }

        // BR2 - the item must exist on the menu
        CatalogItem item = catalogRepo.findById(itemId);
        if (item == null) {
            return CartResult.failure(MSG_NOT_FOUND);
        }

        // BR3 - quantity range
        if (quantity < 1 || quantity > MAX_QTY_PER_ITEM) {
            return CartResult.failure(MSG_BAD_QTY);
        }

        // BR4 - item must be in stock
        if (!item.isInStock()) {
            return CartResult.failure("Sorry, " + item.getName() + " is currently out of stock.");
        }

        // BR5 - combined quantity must respect stock and the per-item limit
        int alreadyInCart = cartRepo.getQuantityOf(item.getItemId());
        int newTotal = alreadyInCart + quantity;
        int limit = Math.min(item.getAvailableQuantity(), MAX_QTY_PER_ITEM);
        if (newTotal > limit) {
            int canAdd = limit - alreadyInCart;
            return CartResult.failure("Only " + canAdd + " more x " + item.getName()
                    + " can be added (in cart: " + alreadyInCart
                    + ", limit: " + limit + ").");
        }

        // Save: merge with the existing line or create a new one
        CartItem existing = cartRepo.findByItemId(item.getItemId());
        if (existing != null) {
            cartRepo.save(existing.withAddedQuantity(quantity));
        } else {
            cartRepo.save(new CartItem(item.getItemId(), item.getName(),
                    item.getUnitPrice(), quantity));
        }
        return CartResult.success(quantity + " x " + item.getName() + " added to cart.");
    }

    /**
     * Removes one item line from the cart.
     *
     * @param itemId ID of the item to remove
     * @return success if the item was in the cart, failure otherwise
     */
    public CartResult removeFromCart(String itemId) {
        CartItem line = cartRepo.findByItemId(itemId);
        if (line == null) {
            return CartResult.failure("Item is not in your cart.");
        }
        cartRepo.remove(itemId);
        return CartResult.success(line.getName() + " removed from cart.");
    }

    /** @return Read-only list of the cart lines */
    public List<CartItem> viewCart() {
        return cartRepo.findAll();
    }

    /** @return Sum of all line subtotals in BHD, rounded to 3 decimals */
    public double getCartTotal() {
        double total = 0.0;
        for (CartItem line : cartRepo.findAll()) {
            total += line.getSubtotal();
        }
        return Math.round(total * 1000.0) / 1000.0;
    }

    /** @return Total number of units across all lines */
    public int getTotalUnits() {
        int units = 0;
        for (CartItem line : cartRepo.findAll()) {
            units += line.getQuantity();
        }
        return units;
    }

    /**
     * Empties the cart.
     *
     * @return "Cart cleared."
     */
    public String clearCart() {
        cartRepo.clearCart();
        return MSG_CART_CLEARED;
    }

    /** @return true if the cart has no items */
    public boolean isCartEmpty() {
        return cartRepo.isEmpty();
    }
}
