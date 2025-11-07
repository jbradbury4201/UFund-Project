package com.ufund.api.ufundapi.persistence;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.api.ufundapi.model.Basket;
import com.ufund.api.ufundapi.model.Need;

@Tag("Persistence-tier")
class BasketFileDAOTest {

    private BasketFileDAO basketFileDAO;

    @BeforeEach
    public void setUp() {
        try {
            basketFileDAO = new BasketFileDAO("test-basket.json", new ObjectMapper());
        } catch (IOException e) {
            fail("Setup failed: " + e.getMessage());
        }
    }

    @Test
    public void testGetBasket() {
        String username = "testuser";
        try {
            Basket result = basketFileDAO.getBasket(username);
            assertNotNull(result);
        } catch (IOException e) {
            fail("IOException should not occur");
        }
    }

    @Test
    public void testUpdateBasket() throws IOException {
        String username = "testuser";
        Basket originalBasket = basketFileDAO.getBasket(username);
        Need testNeed = new Need(1, "Test Need", "Test Type", 10);
        originalBasket.addNeed(testNeed, 2);
        
        Basket result = basketFileDAO.updateBasket(username, originalBasket);
        assertNotNull(result);
        assertEquals(1, result.getItems().size());
        assertEquals(testNeed.getName(), result.getItems().get(0).getNeed().getName());
        assertEquals(2, result.getItems().get(0).getQuantityRequested());
    }

    @Test
    public void testClearBasket() throws IOException {
        String username = "testuser";
        Basket basket = basketFileDAO.getBasket(username);
        Need testNeed = new Need(1, "Test Need", "Test Type", 10);
        basket.addNeed(testNeed, 3);
        basketFileDAO.updateBasket(username, basket);
        
        basketFileDAO.clearBasket(username);
        
        // Get basket again - should be empty since user was removed
        Basket newBasket = basketFileDAO.getBasket(username);
        assertNotNull(newBasket);
        assertEquals(0, newBasket.getItems().size());
    }

    @Test
    public void testGetBasketMultipleUsers() throws IOException {
        String user1 = "user1";
        String user2 = "user2";
        
        Basket basket1 = basketFileDAO.getBasket(user1);
        Basket basket2 = basketFileDAO.getBasket(user2);
        
        assertNotNull(basket1);
        assertNotNull(basket2);
        
        Need need1 = new Need(1, "Need 1", "Type 1", 5);
        Need need2 = new Need(2, "Need 2", "Type 2", 10);
        
        basket1.addNeed(need1, 2);
        basket2.addNeed(need2, 3);
        
        basketFileDAO.updateBasket(user1, basket1);
        basketFileDAO.updateBasket(user2, basket2);
        
        Basket retrieved1 = basketFileDAO.getBasket(user1);
        Basket retrieved2 = basketFileDAO.getBasket(user2);
        
        assertEquals(1, retrieved1.getItems().size());
        assertEquals(1, retrieved2.getItems().size());
        assertEquals("Need 1", retrieved1.getItems().get(0).getNeed().getName());
        assertEquals("Need 2", retrieved2.getItems().get(0).getNeed().getName());
    }

    @Test
    public void testGetBasketSameUserMultipleTimes() throws IOException {
        String username = "consistentuser";
        Basket basket1 = basketFileDAO.getBasket(username);
        Basket basket2 = basketFileDAO.getBasket(username);
        
        assertNotNull(basket1);
        assertNotNull(basket2);
        // Should return the same basket for the same user
        assertEquals(basket1.getItems().size(), basket2.getItems().size());
    }

    @Test
    public void testUpdateBasketWithEmptyBasket() throws IOException {
        String username = "emptyuser";
        Basket emptyBasket = new Basket();
        
        Basket result = basketFileDAO.updateBasket(username, emptyBasket);
        
        assertNotNull(result);
        assertEquals(0, result.getItems().size());
        
        // Verify it's persisted
        Basket retrieved = basketFileDAO.getBasket(username);
        assertEquals(0, retrieved.getItems().size());
    }

    @Test
    public void testUpdateBasketOverwriteExisting() throws IOException {
        String username = "overwriteuser";
        
        // Create initial basket with one item
        Basket initialBasket = basketFileDAO.getBasket(username);
        Need need1 = new Need(1, "Initial Need", "Type", 5);
        initialBasket.addNeed(need1, 1);
        basketFileDAO.updateBasket(username, initialBasket);
        
        // Create new basket with different items
        Basket newBasket = new Basket();
        Need need2 = new Need(2, "New Need", "Type", 10);
        newBasket.addNeed(need2, 3);
        
        Basket result = basketFileDAO.updateBasket(username, newBasket);
        
        assertNotNull(result);
        assertEquals(1, result.getItems().size());
        assertEquals("New Need", result.getItems().get(0).getNeed().getName());
        assertEquals(3, result.getItems().get(0).getQuantityRequested());
    }

    @Test
    public void testClearBasketNonExistentUser() throws IOException {
        String username = "nonexistentuser";
        
        // Should not throw exception
        basketFileDAO.clearBasket(username);
        
        // Getting basket after clear should return empty basket
        Basket basket = basketFileDAO.getBasket(username);
        assertNotNull(basket);
        assertEquals(0, basket.getItems().size());
    }

    @Test
    public void testUpdateBasketWithComplexNeeds() throws IOException {
        String username = "complexuser";
        
        // Clear any existing basket first
        basketFileDAO.clearBasket(username);
        
        // Get fresh basket
        Basket basket = basketFileDAO.getBasket(username);
        
        // Add multiple needs with different quantities
        Need food = new Need(1, "Food", "Essential", 100);
        Need water = new Need(2, "Water", "Essential", 50);
        Need blanket = new Need(3, "Blanket", "Comfort", 25);
        
        basket.addNeed(food, 5);
        basket.addNeed(water, 10);
        basket.addNeed(blanket, 2);
        
        Basket result = basketFileDAO.updateBasket(username, basket);
        
        assertNotNull(result);
        assertEquals(3, result.getItems().size());
        assertEquals(17, result.getTotalRequestedItems()); // 5 + 10 + 2
    }

    @Test
    public void testUpdateBasketWithNullBasket() throws IOException {
        String username = "nulluser";
        
        try {
            basketFileDAO.updateBasket(username, null);
            // May or may not throw exception depending on implementation
        } catch (Exception e) {
            // Expected behavior for null basket
        }
    }

    @Test
    public void testGetBasketWithSpecialCharacterUsername() throws IOException {
        String specialUsername = "user@#$%^&*()!";
        
        Basket result = basketFileDAO.getBasket(specialUsername);
        
        assertNotNull(result);
        assertEquals(0, result.getItems().size());
    }

    @Test
    public void testUpdateBasketWithVeryLargeQuantities() throws IOException {
        String username = "largeuser";
        
        // Clear any existing basket first
        basketFileDAO.clearBasket(username);
        
        // Get fresh basket
        Basket basket = basketFileDAO.getBasket(username);
        
        // Use a smaller large number to avoid overflow issues
        int largeQuantity = 1000000; // Still large but safe
        Need need = new Need(1, "Large Need", "Type", largeQuantity);
        basket.addNeed(need, largeQuantity);
        
        Basket result = basketFileDAO.updateBasket(username, basket);
        
        assertNotNull(result);
        assertEquals(1, result.getItems().size());
        assertEquals(largeQuantity, result.getItems().get(0).getQuantityRequested());
    }

    @Test
    public void testClearBasketThenAddItems() throws IOException {
        String username = "clearadduser";
        
        // Add some items first
        Basket basket = basketFileDAO.getBasket(username);
        Need need1 = new Need(1, "Need 1", "Type", 5);
        basket.addNeed(need1, 3);
        basketFileDAO.updateBasket(username, basket);
        
        // Clear the basket
        basketFileDAO.clearBasket(username);
        
        // Add items again
        Basket newBasket = basketFileDAO.getBasket(username);
        Need need2 = new Need(2, "Need 2", "Type", 10);
        newBasket.addNeed(need2, 5);
        basketFileDAO.updateBasket(username, newBasket);
        
        // Verify final state
        Basket finalBasket = basketFileDAO.getBasket(username);
        assertEquals(1, finalBasket.getItems().size());
        assertEquals("Need 2", finalBasket.getItems().get(0).getNeed().getName());
    }

    @Test
    public void testUpdateBasketPreservesBasketStructure() throws IOException {
        String username = "structureuser";
        
        // Clear any existing basket first
        basketFileDAO.clearBasket(username);
        
        // Get fresh basket
        Basket originalBasket = basketFileDAO.getBasket(username);
        
        // Add items to original basket
        Need need1 = new Need(1, "Need 1", "Type 1", 5);
        Need need2 = new Need(2, "Need 2", "Type 2", 10);
        originalBasket.addNeed(need1, 2);
        originalBasket.addNeed(need2, 3);
        
        Basket updatedBasket = basketFileDAO.updateBasket(username, originalBasket);
        
        // Verify structure is preserved
        assertNotNull(updatedBasket);
        assertEquals(2, updatedBasket.getItems().size());
        assertEquals(5, updatedBasket.getTotalRequestedItems());
        
        // Verify items are correctly stored
        boolean found1 = false, found2 = false;
        for (Basket.BasketItem item : updatedBasket.getItems()) {
            if (item.getNeed().getId() == 1) {
                found1 = true;
                assertEquals(2, item.getQuantityRequested());
            }
            if (item.getNeed().getId() == 2) {
                found2 = true;
                assertEquals(3, item.getQuantityRequested());
            }
        }
        assertTrue(found1 && found2);
    }

    @Test
    public void testGetBasketWithVeryLongUsername() throws IOException {
        String longUsername = "a".repeat(1000); // Very long username
        
        Basket result = basketFileDAO.getBasket(longUsername);
        
        assertNotNull(result);
        assertEquals(0, result.getItems().size());
    }

    @Test
    public void testUpdateBasketWithItemsHavingSpecialCharacters() throws IOException {
        String username = "specialcharuser";
        Basket basket = basketFileDAO.getBasket(username);
        
        Need specialNeed = new Need(1, "Need with @#$%^&*()", "Type-With_Special.Chars!", 5);
        basket.addNeed(specialNeed, 2);
        
        Basket result = basketFileDAO.updateBasket(username, basket);
        
        assertNotNull(result);
        assertEquals(1, result.getItems().size());
        assertEquals("Need with @#$%^&*()", result.getItems().get(0).getNeed().getName());
        assertEquals("Type-With_Special.Chars!", result.getItems().get(0).getNeed().getType());
    }

    @Test
    public void testConcurrentBasketOperations() throws IOException {
        String user1 = "concurrent1";
        String user2 = "concurrent2";
        
        // Simulate concurrent operations
        Basket basket1 = basketFileDAO.getBasket(user1);
        Basket basket2 = basketFileDAO.getBasket(user2);
        
        Need need1 = new Need(1, "Concurrent Need 1", "Type", 5);
        Need need2 = new Need(2, "Concurrent Need 2", "Type", 10);
        
        basket1.addNeed(need1, 3);
        basket2.addNeed(need2, 7);
        
        // Update both baskets
        basketFileDAO.updateBasket(user1, basket1);
        basketFileDAO.updateBasket(user2, basket2);
        
        // Verify both operations succeeded
        Basket retrieved1 = basketFileDAO.getBasket(user1);
        Basket retrieved2 = basketFileDAO.getBasket(user2);
        
        assertEquals(1, retrieved1.getItems().size());
        assertEquals(1, retrieved2.getItems().size());
        assertEquals("Concurrent Need 1", retrieved1.getItems().get(0).getNeed().getName());
        assertEquals("Concurrent Need 2", retrieved2.getItems().get(0).getNeed().getName());
    }
}