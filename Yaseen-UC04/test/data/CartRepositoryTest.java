package data;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for data.CartRepository (UC-04 Add to Cart).
 * Author: Yaseen Mohamed Mesbah (ITSE403)
 * Covers save/replace, lookups, removal, clearing and the read-only list.
 */
class CartRepositoryTest {

    private CartRepository repo;

    @BeforeEach
    void setUp() {
        repo = new CartRepository();
    }

    @Test
    void testNewRepository_IsEmpty() {
        assertTrue(repo.isEmpty());
        assertEquals(0, repo.lineCount());
    }

    @Test
    void testSave_NewItem_IsStored() {
        repo.save(new CartItem("I001", "Pepperoni Pizza (Large)", 4.500, 2));

        assertFalse(repo.isEmpty());
        assertEquals(2, repo.getQuantityOf("I001"));
    }

    @Test
    void testSave_SameItemId_ReplacesLine() {
        repo.save(new CartItem("I001", "Pepperoni Pizza (Large)", 4.500, 2));
        repo.save(new CartItem("I001", "Pepperoni Pizza (Large)", 4.500, 5));

        assertEquals(1, repo.lineCount());
        assertEquals(5, repo.getQuantityOf("I001"));
    }

    @Test
    void testSave_Null_IsIgnored() {
        repo.save(null);

        assertTrue(repo.isEmpty());
    }

    @Test
    void testGetQuantityOf_ItemNotInCart_ReturnsZero() {
        assertEquals(0, repo.getQuantityOf("I002"));
        assertEquals(0, repo.getQuantityOf(null));
    }

    @Test
    void testFindAll_KeepsInsertionOrder() {
        repo.save(new CartItem("I004", "Garlic Bread", 1.200, 1));
        repo.save(new CartItem("I001", "Pepperoni Pizza (Large)", 4.500, 1));

        List<CartItem> lines = repo.findAll();
        assertEquals("I004", lines.get(0).getItemId());
        assertEquals("I001", lines.get(1).getItemId());
    }

    @Test
    void testFindAll_ReturnsReadOnlyList() {
        repo.save(new CartItem("I004", "Garlic Bread", 1.200, 1));

        List<CartItem> lines = repo.findAll();
        assertThrows(UnsupportedOperationException.class,
                () -> lines.add(new CartItem("I002", "Margherita Pizza (Medium)", 3.200, 1)));
        assertEquals(1, repo.lineCount());
    }

    @Test
    void testRemove_ExistingAndMissingItem() {
        repo.save(new CartItem("I004", "Garlic Bread", 1.200, 1));

        assertTrue(repo.remove("I004"));
        assertFalse(repo.remove("I004"));
        assertFalse(repo.remove(null));
        assertTrue(repo.isEmpty());
    }

    @Test
    void testClearCart_RemovesAllLines() {
        repo.save(new CartItem("I001", "Pepperoni Pizza (Large)", 4.500, 2));
        repo.save(new CartItem("I004", "Garlic Bread", 1.200, 3));

        repo.clearCart();

        assertTrue(repo.isEmpty());
    }
}
