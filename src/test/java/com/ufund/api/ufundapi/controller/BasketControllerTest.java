package com.ufund.api.ufundapi.controller;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.ufund.api.ufundapi.model.Basket;
import com.ufund.api.ufundapi.service.BasketService;

public class BasketControllerTest {

    // ---------- GET /{username}/basket ----------
    @Test
    public void testGetBasket_OK() throws IOException {
        String username = "testuser";
        Basket mockBasket = mock(Basket.class);
        BasketService mockBasketService = mock(BasketService.class);
        when(mockBasketService.getBasket(username)).thenReturn(mockBasket);

        BasketController basketController = new BasketController(mockBasketService);
        ResponseEntity<Basket> response = basketController.getBasket(username);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockBasket, response.getBody());
        verify(mockBasketService, times(1)).getBasket(username);
    }

    @Test
    public void testGetBasket_InternalServerError() throws IOException {
        String username = "testuser";
        BasketService mockBasketService = mock(BasketService.class);
        when(mockBasketService.getBasket(username)).thenThrow(new IOException("Simulated IO Error"));

        BasketController basketController = new BasketController(mockBasketService);
        ResponseEntity<Basket> response = basketController.getBasket(username);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(mockBasketService, times(1)).getBasket(username);
    }

    // ---------- POST /{username}/basket/add ----------
    @Test
    public void testAddItem_OK() throws IOException {
        String username = "testuser";
        int needId = 1;
        int quantity = 2;
        Basket mockBasket = mock(Basket.class);
        BasketService mockBasketService = mock(BasketService.class);
        when(mockBasketService.addItem(username, needId, quantity)).thenReturn(mockBasket);

        BasketController basketController = new BasketController(mockBasketService);
        BasketController.AddItemRequest request = new BasketController.AddItemRequest();
        request.setNeedId(needId);
        request.setQuantity(quantity);
        
        ResponseEntity<?> response = basketController.addItem(username, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockBasket, response.getBody());
        verify(mockBasketService, times(1)).addItem(username, needId, quantity);
    }

    @Test
    public void testAddItem_BadRequest() throws IOException {
        String username = "testuser";
        int needId = 1;
        int quantity = 0;
        BasketService mockBasketService = mock(BasketService.class);
        when(mockBasketService.addItem(username, needId, quantity))
            .thenThrow(new IllegalArgumentException("Invalid quantity"));

        BasketController basketController = new BasketController(mockBasketService);
        BasketController.AddItemRequest request = new BasketController.AddItemRequest();
        request.setNeedId(needId);
        request.setQuantity(quantity);
        
        ResponseEntity<?> response = basketController.addItem(username, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid quantity", response.getBody());
        verify(mockBasketService, times(1)).addItem(username, needId, quantity);
    }

    @Test
    public void testAddItem_InternalServerError() throws IOException {
        String username = "testuser";
        int needId = 1;
        int quantity = 2;
        BasketService mockBasketService = mock(BasketService.class);
        when(mockBasketService.addItem(username, needId, quantity))
            .thenThrow(new IOException("Simulated IO Error"));

        BasketController basketController = new BasketController(mockBasketService);
        BasketController.AddItemRequest request = new BasketController.AddItemRequest();
        request.setNeedId(needId);
        request.setQuantity(quantity);
        
        ResponseEntity<?> response = basketController.addItem(username, request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(mockBasketService, times(1)).addItem(username, needId, quantity);
    }

    // ---------- DELETE /{username}/basket/remove/{needId} ----------
    @Test
    public void testRemoveItem_OK() throws IOException {
        String username = "testuser";
        int needId = 1;
        Basket mockBasket = mock(Basket.class);
        BasketService mockBasketService = mock(BasketService.class);
        when(mockBasketService.removeItem(username, needId)).thenReturn(mockBasket);

        BasketController basketController = new BasketController(mockBasketService);
        ResponseEntity<Basket> response = basketController.removeItem(username, needId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockBasket, response.getBody());
        verify(mockBasketService, times(1)).removeItem(username, needId);
    }

    @Test
    public void testRemoveItem_InternalServerError() throws IOException {
        String username = "testuser";
        int needId = 1;
        BasketService mockBasketService = mock(BasketService.class);
        when(mockBasketService.removeItem(username, needId))
            .thenThrow(new IOException("Simulated IO Error"));

        BasketController basketController = new BasketController(mockBasketService);
        ResponseEntity<Basket> response = basketController.removeItem(username, needId);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(mockBasketService, times(1)).removeItem(username, needId);
    }

    // ---------- PUT /{username}/basket/update/{needId} ----------
    @Test
    public void testUpdateItemQuantity_OK() throws IOException {
        String username = "testuser";
        int needId = 1;
        int quantity = 5;
        Basket mockBasket = mock(Basket.class);
        BasketService mockBasketService = mock(BasketService.class);
        when(mockBasketService.updateItemQuantity(username, needId, quantity)).thenReturn(mockBasket);

        BasketController basketController = new BasketController(mockBasketService);
        ResponseEntity<Basket> response = basketController.updateItemQuantity(username, needId, quantity);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockBasket, response.getBody());
        verify(mockBasketService, times(1)).updateItemQuantity(username, needId, quantity);
    }

    @Test
    public void testUpdateItemQuantity_InternalServerError() throws IOException {
        String username = "testuser";
        int needId = 1;
        int quantity = 5;
        BasketService mockBasketService = mock(BasketService.class);
        when(mockBasketService.updateItemQuantity(username, needId, quantity))
            .thenThrow(new IOException("Simulated IO Error"));

        BasketController basketController = new BasketController(mockBasketService);
        ResponseEntity<Basket> response = basketController.updateItemQuantity(username, needId, quantity);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(mockBasketService, times(1)).updateItemQuantity(username, needId, quantity);
    }

    // ---------- DELETE /{username}/basket/clear ----------
    @Test
    public void testClearBasket_OK() throws IOException {
        String username = "testuser";
        BasketService mockBasketService = mock(BasketService.class);
        doNothing().when(mockBasketService).clearBasket(username);

        BasketController basketController = new BasketController(mockBasketService);
        ResponseEntity<Void> response = basketController.clearBasket(username);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(mockBasketService, times(1)).clearBasket(username);
    }

    @Test
    public void testClearBasket_InternalServerError() throws IOException {
        String username = "testuser";
        BasketService mockBasketService = mock(BasketService.class);
        doThrow(new IOException("Simulated IO Error")).when(mockBasketService).clearBasket(username);

        BasketController basketController = new BasketController(mockBasketService);
        ResponseEntity<Void> response = basketController.clearBasket(username);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(mockBasketService, times(1)).clearBasket(username);
    }
}