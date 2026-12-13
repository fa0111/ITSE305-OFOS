package data;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for data.CartItem (UC-04 Add to Cart).
 * Author: Yaseen Mohamed Mesbah (ITSE403)
 * Covers quantity validation, subtotal rounding and immutability.
 */
class CartItemTest {

    @Test
    void testConstructor_ValidQuantity_StoresFields() {
        CartItem line = new CartItem("I001", "Pepperoni Pizza (Large)", 4.500, 2);

        assertEquals("I001", line.getItemId());
        assertEquals("Pepperoni Pizza (Large)", line.getName());
        assertEquals(4.500, line.getUnitPrice(), 0.0001);
        assertEquals(2, line.getQuantity());
    }

    @Test
    void testConstructor_QuantityOne_BoundaryAccepted() {
        assertEquals(1, new CartItem("I004", "Garlic Bread", 1.200, 1).getQuantity());
    }

    @Test
    void testConstructor_QuantityZero_ThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new CartItem("I004", "Garlic Bread", 1.200, 0));
    }

    @Test
    void testConstructor_NegativeQuantity_ThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new CartItem("I004", "Garlic Bread", 1.200, -3));
    }

    @Test
    void testGetSubtotal_MultipliesPriceByQuantity() {
        assertEquals(9.000, new CartItem("I001", "Pepperoni Pizza (Large)", 4.500, 2).getSubtotal(), 0.0001);
    }

    @Test
    void testGetSubtotal_RoundsToThreeDecimals() {
        // 0.400 x 3 = 1.2000000000000002 in floating point
        assertEquals(1.200, new CartItem("I006", "Soft Drink (Can)", 0.400, 3).getSubtotal(), 0.0);
    }

    @Test
    void testWithAddedQuantity_ReturnsNewObjectAndKeepsOriginal() {
        CartItem original = new CartItem("I001", "Pepperoni Pizza (Large)", 4.500, 2);
        CartItem updated = original.withAddedQuantity(3);

        assertEquals(5, updated.getQuantity());
        assertEquals(2, original.getQuantity());
        assertNotSame(original, updated);
        assertEquals(original.getItemId(), updated.getItemId());
    }
}
