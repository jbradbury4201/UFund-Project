package com.ufund.api.ufundapi.service;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ufund.api.ufundapi.model.Basket;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.persistence.BasketFileDAO;
import com.ufund.api.ufundapi.persistence.NeedDAO;

public class BasketServiceTest {

    private BasketService basketService;
    private BasketFileDAO mockBasketFileDAO;
    private NeedDAO mockNeedDAO;
    private Basket testBasket;
    private Need testNeed;

    @BeforeEach
    void setUp() {
        mockBasketFileDAO = mock(BasketFileDAO.class);
        mockNeedDAO = mock(NeedDAO.class);
        basketService = new BasketService(mockBasketFileDAO, mockNeedDAO);
        testBasket = new Basket();
        testNeed = new Need(1, "Test Need", "Test Type", 10);
    }

    @Test
    void testGetBasket() throws IOException {
        String username = "testuser";
        when(mockBasketFileDAO.getBasket(username)).thenReturn(testBasket);

        Basket result = basketService.getBasket(username);

        assertNotNull(result);
        assertEquals(testBasket, result);
        verify(mockBasketFileDAO, times(1)).getBasket(username);
    }

    @Test
    void testAddItem_ValidNeed() throws IOException {
        String username = "testuser";
        int needId = 1;
        int quantity = 2;
        
        when(mockNeedDAO.getNeed(needId)).thenReturn(testNeed);
        when(mockBasketFileDAO.getBasket(username)).thenReturn(testBasket);
        when(mockBasketFileDAO.updateBasket(username, testBasket)).thenReturn(testBasket);

        Basket result = basketService.addItem(username, needId, quantity);

        assertNotNull(result);
        assertEquals(testBasket, result);
        verify(mockNeedDAO, times(1)).getNeed(needId);
        verify(mockBasketFileDAO, times(1)).getBasket(username);
        verify(mockBasketFileDAO, times(1)).updateBasket(username, testBasket);
    }

    @Test
    void testAddItem_InvalidNeed() throws IOException {
        String username = "testuser";
        int needId = 999;
        int quantity = 2;
        
        when(mockNeedDAO.getNeed(needId)).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> {
            basketService.addItem(username, needId, quantity);
        });

        verify(mockNeedDAO, times(1)).getNeed(needId);
        verify(mockBasketFileDAO, never()).getBasket(username);
        verify(mockBasketFileDAO, never()).updateBasket(any(), any());
    }

    @Test
    void testRemoveItem() throws IOException {
        String username = "testuser";
        int needId = 1;
        
        when(mockBasketFileDAO.getBasket(username)).thenReturn(testBasket);
        when(mockBasketFileDAO.updateBasket(username, testBasket)).thenReturn(testBasket);

        Basket result = basketService.removeItem(username, needId);

        assertNotNull(result);
        assertEquals(testBasket, result);
        verify(mockBasketFileDAO, times(1)).getBasket(username);
        verify(mockBasketFileDAO, times(1)).updateBasket(username, testBasket);
    }

    @Test
    void testUpdateItemQuantity() throws IOException {
        String username = "testuser";
        int needId = 1;
        int quantity = 5;
        
        when(mockBasketFileDAO.getBasket(username)).thenReturn(testBasket);
        when(mockBasketFileDAO.updateBasket(username, testBasket)).thenReturn(testBasket);

        Basket result = basketService.updateItemQuantity(username, needId, quantity);

        assertNotNull(result);
        assertEquals(testBasket, result);
        verify(mockBasketFileDAO, times(1)).getBasket(username);
        verify(mockBasketFileDAO, times(1)).updateBasket(username, testBasket);
    }

    @Test
    void testClearBasket() throws IOException {
        String username = "testuser";
        
        doNothing().when(mockBasketFileDAO).clearBasket(username);

        basketService.clearBasket(username);

        verify(mockBasketFileDAO, times(1)).clearBasket(username);
    }

    @Test
    void testGetBasket_IOException() throws IOException {
        String username = "testuser";
        when(mockBasketFileDAO.getBasket(username)).thenThrow(new IOException("Simulated IO Error"));

        assertThrows(IOException.class, () -> {
            basketService.getBasket(username);
        });

        verify(mockBasketFileDAO, times(1)).getBasket(username);
    }

    @Test
    void testAddItem_IOException() throws IOException {
        String username = "testuser";
        int needId = 1;
        int quantity = 2;
        
        when(mockNeedDAO.getNeed(needId)).thenReturn(testNeed);
        when(mockBasketFileDAO.getBasket(username)).thenThrow(new IOException("Simulated IO Error"));

        assertThrows(IOException.class, () -> {
            basketService.addItem(username, needId, quantity);
        });

        verify(mockNeedDAO, times(1)).getNeed(needId);
        verify(mockBasketFileDAO, times(1)).getBasket(username);
    }
}