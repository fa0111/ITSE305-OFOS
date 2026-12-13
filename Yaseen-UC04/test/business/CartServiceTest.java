package business;

import data.CartItem;
import data.CartRepository;
import data.CatalogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit and integration tests for business.CartService (UC-04 Add to Cart).
 * Author: Yaseen Mohamed Mesbah (ITSE403)
 * Each business rule (BR1-BR5) is tested with valid, invalid and boundary
 * inputs, using a fresh CartRepository and CatalogRepository per test.
 */
class CartServiceTest {

    private CartService service;
    private CartRepository cartRepo;

    @BeforeEach
    void setUp() {
        cartRepo = new CartRepository();
        service = new CartService(cartRepo, new CatalogRepository());
    }

    // ─── Main success flow ───────────────────────────────────────────

    @Test
    void testAddToCart_ValidItem_ReturnsSuccess() {
        CartResult result = service.addToCart("I001", 2);

        assertTrue(result.isSuccess());
        assertEquals("2 x Pepperoni Pizza (Large) added to cart.", result.getMessage());
        assertEquals(2, cartRepo.getQuantityOf("I001"));
    }

    @Test
    void testAddToCart_ItemIdWithSpaces_IsAccepted() {
        assertTrue(service.addToCart("  I004 ", 1).isSuccess());
        assertEquals(1, cartRepo.getQuantityOf("I004"));
    }

    @Test
    void testAddToCart_SameItemTwice_MergesIntoOneLine() {
        service.addToCart("I001", 2);
        service.addToCart("I001", 1);

        List<CartItem> lines = service.viewCart();
        assertEquals(1, lines.size());
        assertEquals(3, lines.get(0).getQuantity());
    }

    @Test
    void testAddToCart_DifferentItems_CreateSeparateLines() {
        service.addToCart("I001", 1);
        service.addToCart("I007", 1);   // Burger Lab item

        assertEquals(2, service.viewCart().size());
    }

    // ─── BR1: item must be selected ──────────────────────────────────

    @Test
    void testAddToCart_NullItem_BR1Failure() {
        CartResult result = service.addToCart(null, 1);

        assertFalse(result.isSuccess());
        assertEquals(CartService.MSG_NO_ITEM, result.getMessage());
    }

    @Test
    void testAddToCart_EmptyItem_BR1Failure() {
        assertEquals(CartService.MSG_NO_ITEM, service.addToCart("", 1).getMessage());
    }

    @Test
    void testAddToCart_BlankItem_BR1Failure() {
        assertEquals(CartService.MSG_NO_ITEM, service.addToCart("   ", 1).getMessage());
        assertTrue(service.isCartEmpty());
    }

    // ─── BR2: item must exist ────────────────────────────────────────

    @Test
    void testAddToCart_UnknownItem_BR2Failure() {
        CartResult result = service.addToCart("I999", 1);

        assertFalse(result.isSuccess());
        assertEquals(CartService.MSG_NOT_FOUND, result.getMessage());
        assertTrue(service.isCartEmpty());
    }

    // ─── BR3: quantity range 1..20 (boundary values) ─────────────────

    @Test
    void testAddToCart_QuantityZero_BR3Failure() {
        CartResult result = service.addToCart("I002", 0);

        assertFalse(result.isSuccess());
        assertEquals(CartService.MSG_BAD_QTY, result.getMessage());
    }

    @Test
    void testAddToCart_NegativeQuantity_BR3Failure() {
        assertFalse(service.addToCart("I002", -1).isSuccess());
        assertTrue(service.isCartEmpty());
    }

    @Test
    void testAddToCart_QuantityOne_LowerBoundaryAccepted() {
        assertTrue(service.addToCart("I002", 1).isSuccess());
    }

    @Test
    void testAddToCart_QuantityTwenty_UpperBoundaryAccepted() {
        // I002 Margherita has stock 20
        assertTrue(service.addToCart("I002", 20).isSuccess());
        assertEquals(20, cartRepo.getQuantityOf("I002"));
    }

    @Test
    void testAddToCart_QuantityTwentyOne_BR3Failure() {
        // I006 Soft Drink has stock 100, so only the per-item limit applies
        CartResult result = service.addToCart("I006", 21);

        assertFalse(result.isSuccess());
        assertEquals(CartService.MSG_BAD_QTY, result.getMessage());
    }

    // ─── BR4: item must be in stock ──────────────────────────────────

    @Test
    void testAddToCart_OutOfStockItem_BR4Failure() {
        CartResult result = service.addToCart("I005", 1);   // Cheese Pasta, stock 0

        assertFalse(result.isSuccess());
        assertEquals("Sorry, Cheese Pasta is currently out of stock.", result.getMessage());
        assertTrue(service.isCartEmpty());
    }

    @Test
    void testAddToCart_SushiBayItemOutOfStock_BR4Failure() {
        assertFalse(service.addToCart("I010", 1).isSuccess());
    }

    // ─── BR5: combined quantity vs stock and limit ───────────────────

    @Test
    void testAddToCart_ExactlyStock_Accepted() {
        // I003 BBQ Chicken Pizza has stock 10
        assertTrue(service.addToCart("I003", 10).isSuccess());
    }

    @Test
    void testAddToCart_MoreThanStock_BR5Failure() {
        CartResult result = service.addToCart("I003", 11);

        assertFalse(result.isSuccess());
        assertTrue(result.getMessage().startsWith("Only 10 more x BBQ Chicken Pizza (Large)"));
    }

    @Test
    void testAddToCart_CombinedQuantityExceedsStock_BR5FailureAndCartUnchanged() {
        service.addToCart("I003", 8);
        CartResult result = service.addToCart("I003", 3);

        assertFalse(result.isSuccess());
        assertEquals("Only 2 more x BBQ Chicken Pizza (Large) can be added (in cart: 8, limit: 10).",
                result.getMessage());
        assertEquals(8, cartRepo.getQuantityOf("I003"));
    }

    @Test
    void testAddToCart_CombinedQuantityExceedsPerItemLimit_BR5Failure() {
        // I006 stock 100 -> limit is 20
        service.addToCart("I006", 15);
        CartResult result = service.addToCart("I006", 6);

        assertFalse(result.isSuccess());
        assertEquals(15, cartRepo.getQuantityOf("I006"));
    }

    // ─── View, total, remove, clear ──────────────────────────────────

    @Test
    void testViewCart_EmptyCart_ReturnsEmptyList() {
        assertTrue(service.viewCart().isEmpty());
        assertTrue(service.isCartEmpty());
    }

    @Test
    void testGetCartTotal_SumsSubtotals() {
        service.addToCart("I001", 2);   // 9.000
        service.addToCart("I004", 3);   // 3.600
        service.addToCart("I006", 4);   // 1.600

        assertEquals(14.200, service.getCartTotal(), 0.0001);
        assertEquals(9, service.getTotalUnits());
    }

    @Test
    void testGetCartTotal_EmptyCart_IsZero() {
        assertEquals(0.0, service.getCartTotal(), 0.0);
        assertEquals(0, service.getTotalUnits());
    }

    @Test
    void testRemoveFromCart_ExistingItem_Success() {
        service.addToCart("I004", 2);

        CartResult result = service.removeFromCart("I004");

        assertTrue(result.isSuccess());
        assertEquals("Garlic Bread removed from cart.", result.getMessage());
        assertTrue(service.isCartEmpty());
    }

    @Test
    void testRemoveFromCart_ItemNotInCart_Failure() {
        CartResult result = service.removeFromCart("I004");

        assertFalse(result.isSuccess());
        assertEquals("Item is not in your cart.", result.getMessage());
    }

    @Test
    void testClearCart_EmptiesCart() {
        service.addToCart("I001", 1);
        service.addToCart("I002", 1);

        assertEquals("Cart cleared.", service.clearCart());
        assertTrue(service.isCartEmpty());
        assertEquals(0.0, service.getCartTotal(), 0.0);
    }

    @Test
    void testIsCartEmpty_ChangesAfterAdd() {
        assertTrue(service.isCartEmpty());
        service.addToCart("I001", 1);
        assertFalse(service.isCartEmpty());
    }

    @Test
    void testDefaultConstructor_UsesSampleCatalog() {
        assertTrue(new CartService().addToCart("I001", 1).isSuccess());
    }
}
