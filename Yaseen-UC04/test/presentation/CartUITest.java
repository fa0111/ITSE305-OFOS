package presentation;

import business.CartResult;
import business.CartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for presentation.CartUI (UC-04 Add to Cart).
 * Author: Yaseen Mohamed Mesbah (ITSE403)
 * Output is captured in a buffer so the printed text can be checked.
 * These tests run the full Presentation -> Business -> Data stack.
 */
class CartUITest {

    private CartService service;
    private ByteArrayOutputStream buffer;
    private CartUI ui;

    @BeforeEach
    void setUp() {
        service = new CartService();
        buffer = new ByteArrayOutputStream();
        ui = uiWithInput("");
    }

    private CartUI uiWithInput(String input) {
        return new CartUI(service, new Scanner(input),
                new PrintStream(buffer, true, StandardCharsets.UTF_8));
    }

    private String output() {
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    void testAddItem_ValidInput_PrintsOkMessage() {
        CartResult result = ui.addItem("I001", "2");

        assertTrue(result.isSuccess());
        assertTrue(output().contains("[OK]    2 x Pepperoni Pizza (Large) added to cart."));
    }

    @Test
    void testAddItem_NonNumericQuantity_RejectedBeforeService() {
        CartResult result = ui.addItem("I001", "abc");

        assertFalse(result.isSuccess());
        assertEquals(CartUI.MSG_QTY_NOT_NUMBER, result.getMessage());
        assertTrue(service.isCartEmpty());
    }

    @Test
    void testAddItem_DecimalQuantity_Rejected() {
        assertEquals(CartUI.MSG_QTY_NOT_NUMBER, ui.addItem("I001", "1.5").getMessage());
    }

    @Test
    void testAddItem_NullOrEmptyQuantity_Rejected() {
        assertFalse(ui.addItem("I001", null).isSuccess());
        assertFalse(ui.addItem("I001", "").isSuccess());
    }

    @Test
    void testAddItem_QuantityWithSpaces_IsTrimmed() {
        assertTrue(ui.addItem("I001", " 3 ").isSuccess());
    }

    @Test
    void testAddItem_BusinessRuleFailure_PrintsErrorMessage() {
        ui.addItem("I005", "1");

        assertTrue(output().contains("[ERROR] Sorry, Cheese Pasta is currently out of stock."));
    }

    @Test
    void testDisplayCart_Empty_PrintsCartIsEmpty() {
        ui.displayCart();

        assertTrue(output().contains("Cart is empty."));
    }

    @Test
    void testDisplayCart_WithItems_PrintsLinesAndTotal() {
        ui.addItem("I001", "2");
        ui.addItem("I004", "3");
        ui.displayCart();

        String out = output();
        assertTrue(out.contains("Pepperoni Pizza (Large)"));
        assertTrue(out.contains("Garlic Bread"));
        assertTrue(out.contains("Total: 12.600 BD"));
    }

    @Test
    void testRemoveItem_PrintsOutcome() {
        ui.addItem("I004", "1");
        ui.removeItem("I004");

        assertTrue(output().contains("Garlic Bread removed from cart."));
    }

    @Test
    void testStart_InteractiveSession_AddViewAndExit() {
        CartUI session = uiWithInput("1\nI002\n2\n2\n9\n5\n");
        session.start();

        String out = output();
        assertTrue(out.contains("2 x Margherita Pizza (Medium) added to cart."));
        assertTrue(out.contains("Total: 6.400 BD"));
        assertTrue(out.contains("Invalid choice."));
        assertTrue(out.contains("Exiting cart..."));
    }

    @Test
    void testStart_RemoveAndClearOptions() {
        CartUI session = uiWithInput("1\nI004\n1\n3\nI004\n4\n5\n");
        session.start();

        String out = output();
        assertTrue(out.contains("Garlic Bread removed from cart."));
        assertTrue(out.contains("Cart cleared."));
        assertTrue(service.isCartEmpty());
    }
}
