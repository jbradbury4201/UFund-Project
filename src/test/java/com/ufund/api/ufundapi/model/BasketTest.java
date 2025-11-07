package com.ufund.api.ufundapi.model;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;




/**
 * Unit tests for the Basket class.
 * 
 * Covers:
 * - Adding items
 * - Updating quantities
 * - Removing items
 * - Total calculation
 * - Edge cases (invalid quantities)
 * - toString() format
 * 
 * @author Jason Bradbury
 */
public class BasketTest {

    private Basket Basket;
    private Need food;
    private Need water;
    private Need blanket;

    @BeforeEach
    public void setup() {
        Basket = new Basket();
        food = new Need(1, "Food", "Essential", 10);
        water = new Need(2, "Water", "Essential", 5);
        blanket = new Need(3, "Blanket", "Clothing", 8);
    }

    @Test
    public void testAddNeed_NewItem_AddsSuccessfully() {
        Basket.addNeed(food, 3);
        assertEquals(1, Basket.getItems().size(), "Basket should contain one item");
        assertEquals(3, Basket.getItems().get(0).getQuantityRequested(), "Quantity requested should match added amount");
        assertEquals(food, Basket.getItems().get(0).getNeed(), "The added Need should match the item in the Basket");
    }

    @Test
    public void testAddNeed_ExistingItem_UpdatesQuantity() {
        Basket.addNeed(food, 2);
        Basket.addNeed(food, 3);
        assertEquals(1, Basket.getItems().size(), "Basket should still have one unique item");
        assertEquals(5, Basket.getItems().get(0).getQuantityRequested(), "Quantity should update cumulatively");
    }

    @Test
    public void testAddNeed_InvalidQuantity_DoesNotAdd() {
        Basket.addNeed(food, 0);
        Basket.addNeed(water, -2);
        assertTrue(Basket.getItems().isEmpty(), "Basket should ignore invalid quantities");
    }

    @Test
    public void testRemoveNeed_RemovesCorrectItem() {
        Basket.addNeed(food, 2);
        Basket.addNeed(water, 1);
        Basket.removeNeed(food.getId());
        assertEquals(1, Basket.getItems().size(), "Basket should have one item after removal");
        assertEquals(water.getId(), Basket.getItems().get(0).getNeed().getId(), "Remaining item should be water");
    }

    @Test
    public void testRemoveNeed_NonexistentItem_NoChange() {
        Basket.addNeed(food, 2);
        Basket.removeNeed(99); // invalid ID
        assertEquals(1, Basket.getItems().size(), "Basket should remain unchanged when removing nonexistent item");
    }

    @Test
    public void testUpdateQuantity_ValidUpdate() {
        Basket.addNeed(food, 2);
        Basket.updateQuantity(food.getId(), 5);
        assertEquals(5, Basket.getItems().get(0).getQuantityRequested(), "Quantity should update to new value");
    }

    @Test
    public void testUpdateQuantity_InvalidQuantity_NoChange() {
        Basket.addNeed(food, 3);
        Basket.updateQuantity(food.getId(), 0);
        assertEquals(3, Basket.getItems().get(0).getQuantityRequested(), "Quantity should remain unchanged after invalid update");
    }

    @Test
    public void testUpdateQuantity_NeedNotFound_NoChange() {
        Basket.addNeed(food, 3);
        Basket.updateQuantity(999, 5);
        assertEquals(3, Basket.getItems().get(0).getQuantityRequested(), "No update should occur for nonexistent need");
    }

    @Test
    public void testGetTotalRequestedItems() {
        Basket.addNeed(food, 2);
        Basket.addNeed(water, 3);
        Basket.addNeed(blanket, 1);
        assertEquals(6, Basket.getTotalRequestedItems(), "Total requested items should sum correctly");
    }

    @Test
    public void testSetItems_ReplacesBasketContents() {
        List<Basket.BasketItem> newItems = new ArrayList<>();
        newItems.add(new Basket.BasketItem(food, 5));
        Basket.setItems(newItems);
        assertEquals(1, Basket.getItems().size());
        assertEquals(5, Basket.getItems().get(0).getQuantityRequested());
    }

    @Test
    public void testToString_ContainsAllKeyInformation() {
        Basket.addNeed(food, 2);
        Basket.addNeed(water, 3);
        String output = Basket.toString();
        
        assertTrue(output.contains("ID"), "toString should include Basket ID");
        assertTrue(output.contains(food.getName()), "toString should include food name");
        assertTrue(output.contains(water.getName()), "toString should include water name");
        assertTrue(output.contains("Quantity Requested"), "toString should include requested quantity label");
    }

    @Test
    public void testBasketItem_SettersAndGetters() {
        Basket.BasketItem item = new Basket.BasketItem(food, 4);
        assertEquals(food, item.getNeed());
        assertEquals(4, item.getQuantityRequested());
        item.setQuantityRequested(10);
        assertEquals(10, item.getQuantityRequested());
        item.setNeed(water);
        assertEquals(water, item.getNeed());
    }

    @Test
    public void testBasketItem_DefaultConstructor() {
        Basket.BasketItem item = new Basket.BasketItem();
        assertNull(item.getNeed());
        assertEquals(0, item.getQuantityRequested());
        
        item.setNeed(food);
        item.setQuantityRequested(5);
        assertEquals(food, item.getNeed());
        assertEquals(5, item.getQuantityRequested());
    }

    @Test
    public void testFindItem_ExistingItem() {
        Basket.addNeed(food, 3);
        Basket.BasketItem found = Basket.findItem(food.getId());
        
        assertNotNull(found);
        assertEquals(food.getId(), found.getNeed().getId());
        assertEquals(3, found.getQuantityRequested());
    }

    @Test
    public void testFindItem_NonExistingItem() {
        Basket.addNeed(food, 3);
        Basket.BasketItem found = Basket.findItem(999);
        
        assertNull(found);
    }

    @Test
    public void testAddNeed_MaximumQuantity() {
        Basket.addNeed(food, Integer.MAX_VALUE);
        assertEquals(1, Basket.getItems().size());
        assertEquals(Integer.MAX_VALUE, Basket.getItems().get(0).getQuantityRequested());
    }

    @Test
    public void testUpdateQuantity_MaximumQuantity() {
        Basket.addNeed(food, 1);
        Basket.updateQuantity(food.getId(), Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, Basket.getItems().get(0).getQuantityRequested());
    }

    @Test
    public void testAddNeed_NegativeQuantity() {
        int initialSize = Basket.getItems().size();
        Basket.addNeed(food, -5);
        assertEquals(initialSize, Basket.getItems().size(), "Negative quantity should not add item");
    }

    @Test
    public void testUpdateQuantity_NegativeQuantity() {
        Basket.addNeed(food, 5);
        int originalQuantity = Basket.getItems().get(0).getQuantityRequested();
        Basket.updateQuantity(food.getId(), -3);
        assertEquals(originalQuantity, Basket.getItems().get(0).getQuantityRequested(), "Negative quantity should not update");
    }

    @Test
    public void testRemoveNeed_FromMultipleItems() {
        Basket.addNeed(food, 2);
        Basket.addNeed(water, 3);
        Basket.addNeed(blanket, 1);
        
        assertEquals(3, Basket.getItems().size());
        
        Basket.removeNeed(water.getId());
        
        assertEquals(2, Basket.getItems().size());
        assertNull(Basket.findItem(water.getId()));
        assertNotNull(Basket.findItem(food.getId()));
        assertNotNull(Basket.findItem(blanket.getId()));
    }

    @Test
    public void testGetTotalRequestedItems_EmptyBasket() {
        assertEquals(0, Basket.getTotalRequestedItems());
    }

    @Test
    public void testGetTotalRequestedItems_SingleItem() {
        Basket.addNeed(food, 7);
        assertEquals(7, Basket.getTotalRequestedItems());
    }

    @Test
    public void testToString_EmptyBasket() {
        String output = Basket.toString();
        assertTrue(output.contains("Basket:"));
        assertFalse(output.contains("ID:"));
    }

    @Test
    public void testSetItems_NullList() {
        Basket.setItems(null);
        assertNull(Basket.getItems());
    }

    @Test
    public void testBasketItem_WithNullNeed() {
        Basket.BasketItem item = new Basket.BasketItem(null, 5);
        assertNull(item.getNeed());
        assertEquals(5, item.getQuantityRequested());
    }
}
