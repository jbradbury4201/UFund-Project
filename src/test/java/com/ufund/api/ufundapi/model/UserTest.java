package com.ufund.api.ufundapi.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the User class.
 * 
 * @author Team
 */
public class UserTest {

    private User user;
    private String testUsername;

    @BeforeEach
    public void setup() {
        testUsername = "testuser";
        user = new User(testUsername);
    }

    @Test
    public void testConstructor() {
        assertEquals(testUsername, user.getUsername());
        assertNotNull(user.getBasket());
        assertEquals(0, user.getBasket().getItems().size());
    }

    @Test
    public void testGetUsername() {
        assertEquals(testUsername, user.getUsername());
    }

    @Test
    public void testGetBasket() {
        Basket basket = user.getBasket();
        assertNotNull(basket);
        assertTrue(basket.getItems().isEmpty());
    }

    @Test
    public void testSetBasket() {
        Basket newBasket = new Basket();
        Need testNeed = new Need(1, "Test Need", "Test Type", 5);
        newBasket.addNeed(testNeed, 2);
        
        user.setBasket(newBasket);
        
        assertEquals(newBasket, user.getBasket());
        assertEquals(1, user.getBasket().getItems().size());
        assertEquals(testNeed.getName(), user.getBasket().getItems().get(0).getNeed().getName());
    }

    @Test
    public void testUserWithDifferentUsername() {
        String differentUsername = "differentuser";
        User differentUser = new User(differentUsername);
        
        assertEquals(differentUsername, differentUser.getUsername());
        assertNotEquals(user.getUsername(), differentUser.getUsername());
        assertNotSame(user.getBasket(), differentUser.getBasket());
    }
}