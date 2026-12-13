package presentation;

import business.CartResult;
import business.CartService;
import data.CartItem;

import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

/**
 * ============================================================
 * OFOS - Online Food Ordering System
 * UC-04: Add to Cart
 * Author: Yaseen Mohamed Mesbah (ITSE403)
 * ============================================================
 *
 * PRESENTATION LAYER - CartUI
 *
 * Console screen for the shopping cart. It reads the customer's input,
 * checks that the quantity is a whole number, passes the request to
 * CartService and prints the result or the cart contents.
 */
public class CartUI {

    public static final String MSG_QTY_NOT_NUMBER = "Quantity must be a whole number.";

    private final CartService cartService;
    private final Scanner scanner;
    private final PrintStream out;

    /**
     * @param cartService Business service for cart operations
     * @param scanner     Input source (System.in or a test string)
     * @param out         Output target (System.out or a test buffer)
     */
    public CartUI(CartService cartService, Scanner scanner, PrintStream out) {
        this.cartService = cartService;
        this.scanner = scanner;
        this.out = out;
    }

    /** Console version reading from System.in and writing to System.out. */
    public CartUI(CartService cartService) {
        this(cartService, new Scanner(System.in), System.out);
    }

    /**
     * Handles "Add to Cart" from raw text input.
     *
     * @param itemId       Item ID typed or selected by the customer
     * @param quantityText Quantity as typed (may be non-numeric)
     * @return CartResult from the service, or a failure if the text is not a number
     */
    public CartResult addItem(String itemId, String quantityText) {
        int qty;
        try {
            qty = Integer.parseInt(quantityText == null ? "" : quantityText.trim());
        } catch (NumberFormatException e) {
            CartResult invalid = CartResult.failure(MSG_QTY_NOT_NUMBER);
            printResult(invalid);
            return invalid;
        }
        CartResult result = cartService.addToCart(itemId, qty);
        printResult(result);
        return result;
    }

    /** Prints the cart as a table with subtotals and the total in BD. */
    public void displayCart() {
        List<CartItem> lines = cartService.viewCart();
        out.println();
        out.println(" Your Cart");
        out.println(" " + "─".repeat(70));
        if (lines.isEmpty()) {
            out.println(" Cart is empty.");
            out.println();
            return;
        }
        out.printf(" %-5s  %-28s  %4s  %11s  %12s%n", "ID", "Item", "Qty", "Unit Price", "Subtotal");
        out.println(" " + "─".repeat(70));
        for (CartItem line : lines) {
            out.printf(" %-5s  %-28s  %4d  %8.3f BD  %9.3f BD%n",
                    line.getItemId(), line.getName(), line.getQuantity(),
                    line.getUnitPrice(), line.getSubtotal());
        }
        out.println(" " + "─".repeat(70));
        out.printf(" Items: %d   Total: %.3f BD%n", cartService.getTotalUnits(),
                cartService.getCartTotal());
        out.println();
    }

    /** Removes an item and prints the outcome. */
    public CartResult removeItem(String itemId) {
        CartResult result = cartService.removeFromCart(itemId);
        printResult(result);
        return result;
    }

    /** Clears the cart and prints the confirmation. */
    public void clearCart() {
        out.println(" [OK]    " + cartService.clearCart());
    }

    private void printResult(CartResult result) {
        out.println((result.isSuccess() ? " [OK]    " : " [ERROR] ") + result.getMessage());
    }

    /** Interactive menu loop (option 5 exits). */
    public void start() {
        boolean running = true;
        while (running) {
            out.println("\n=== Shopping Cart Menu ===");
            out.println("1. Add Item to Cart");
            out.println("2. View Cart");
            out.println("3. Remove Item");
            out.println("4. Clear Cart");
            out.println("5. Exit");
            out.print("Choice: ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    out.print("Enter item ID (e.g. I001): ");
                    String id = scanner.nextLine();
                    out.print("Enter quantity: ");
                    String qty = scanner.nextLine();
                    addItem(id, qty);
                    break;
                case "2":
                    displayCart();
                    break;
                case "3":
                    out.print("Enter item ID to remove: ");
                    removeItem(scanner.nextLine().trim());
                    break;
                case "4":
                    clearCart();
                    break;
                case "5":
                    running = false;
                    out.println("Exiting cart...");
                    break;
                default:
                    out.println("Invalid choice.");
            }
        }
    }
}
