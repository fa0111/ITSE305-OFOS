import business.CartService;
import data.CartRepository;
import data.CatalogRepository;
import presentation.CartUI;

/**
 * ============================================================
 * OFOS - Online Food Ordering System
 * UC-04: Add to Cart
 * Author: Yaseen Mohamed Mesbah (ITSE403)
 * ============================================================
 *
 * MAIN - Application Entry Point
 *
 * Wires the three layers together (manual dependency injection) and
 * runs the UC-04 scenarios:
 *   S1 - SUCCESS   : add items to an empty cart and view it
 *   S2 - SUCCESS   : add the same item again (quantities are merged)
 *   S3 - EXCEPTION : item out of stock (BR4)
 *   S4 - EXCEPTION : invalid quantity: 0, 21 and "abc" (BR3 / input check)
 *   S5 - EXCEPTION : item ID not on the menu, and no item selected (BR2 / BR1)
 *   S6 - EXCEPTION : quantity in cart would exceed stock (BR5)
 *   S7 - SUCCESS   : remove an item and clear the cart
 *
 * Run with the argument "-i" to use the interactive console menu instead.
 */
public class Main {

    public static void main(String[] args) {

        // Data layer
        CartRepository cartRepository = new CartRepository();
        CatalogRepository catalogRepository = new CatalogRepository();
        // Business layer
        CartService cartService = new CartService(cartRepository, catalogRepository);
        // Presentation layer
        CartUI cartUI = new CartUI(cartService);

        if (args.length > 0 && args[0].equals("-i")) {
            cartUI.start();
            return;
        }

        System.out.println("=================================================================");
        System.out.println("  OFOS - Online Food Ordering System");
        System.out.println("  UC-04: Add to Cart  |  Three-Layer Architecture Demo");
        System.out.println("=================================================================");

        System.out.println("\n>>> SCENARIO 1: Add items to an empty cart (Success)");
        cartUI.addItem("I001", "2");   // Pepperoni Pizza (Large)
        cartUI.addItem("I004", "3");   // Garlic Bread
        cartUI.addItem("I006", "4");   // Soft Drink (Can)
        cartUI.displayCart();

        System.out.println(">>> SCENARIO 2: Add the same item again - quantities merge (Success)");
        cartUI.addItem("I001", "1");
        cartUI.displayCart();

        System.out.println(">>> SCENARIO 3: Item out of stock - Cheese Pasta (BR4 Exception)");
        cartUI.addItem("I005", "1");
        System.out.println();

        System.out.println(">>> SCENARIO 4: Invalid quantity input (BR3 Exception)");
        cartUI.addItem("I002", "0");
        cartUI.addItem("I002", "21");
        cartUI.addItem("I002", "abc");
        System.out.println();

        System.out.println(">>> SCENARIO 5: Unknown item / no item selected (BR2 / BR1 Exception)");
        cartUI.addItem("I999", "1");
        cartUI.addItem("", "1");
        System.out.println();

        System.out.println(">>> SCENARIO 6: Quantity exceeds stock - BBQ Chicken Pizza, stock 10 (BR5)");
        cartUI.addItem("I003", "8");
        cartUI.addItem("I003", "3");
        System.out.println();

        System.out.println(">>> SCENARIO 7: Remove an item, then clear the cart (Success)");
        cartUI.removeItem("I004");
        cartUI.displayCart();
        cartUI.clearCart();
        cartUI.displayCart();

        System.out.println("=================================================================");
        System.out.println("  UC-04 demonstration complete.");
        System.out.println("=================================================================");
    }
}
