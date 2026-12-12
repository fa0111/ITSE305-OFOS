package business;

/**
 * ============================================================
 * OFOS - Online Food Ordering System
 * UC-04: Add to Cart
 * Author: Yaseen Mohamed Mesbah (ITSE403)
 * ============================================================
 *
 * BUSINESS LAYER - CartResult (Data Transfer Object)
 *
 * Carries the outcome of a cart operation back to the presentation
 * layer: a success flag and the message to show the customer.
 * Instances are created only through success() and failure().
 */
public class CartResult {

    private final boolean success;
    private final String message;

    private CartResult(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    /**
     * @param message Confirmation message (e.g. "2 x Garlic Bread added to cart.")
     * @return A successful result
     */
    public static CartResult success(String message) {
        return new CartResult(true, message);
    }

    /**
     * @param message Error message explaining which business rule failed
     * @return A failed result
     */
    public static CartResult failure(String message) {
        return new CartResult(false, message);
    }

    public boolean isSuccess() { return success; }

    public String getMessage() { return message; }

    @Override
    public String toString() {
        return "CartResult(success=" + success + ", message=" + message + ")";
    }
}
