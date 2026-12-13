package business;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for business.CartResult (UC-04 Add to Cart).
 * Author: Yaseen Mohamed Mesbah (ITSE403)
 * Checks the success() and failure() factory methods.
 */
class CartResultTest {

    @Test
    void testSuccess_HasSuccessFlagAndMessage() {
        CartResult result = CartResult.success("2 x Garlic Bread added to cart.");

        assertTrue(result.isSuccess());
        assertEquals("2 x Garlic Bread added to cart.", result.getMessage());
    }

    @Test
    void testFailure_HasFailureFlagAndMessage() {
        CartResult result = CartResult.failure("Item not found on the menu.");

        assertFalse(result.isSuccess());
        assertEquals("Item not found on the menu.", result.getMessage());
    }

    @Test
    void testToString_ShowsFlagAndMessage() {
        String text = CartResult.failure("X").toString();

        assertTrue(text.contains("success=false"));
        assertTrue(text.contains("X"));
    }
}
