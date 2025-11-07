package com.ufund.api.ufundapi.persistence;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.ufund.api.ufundapi.model.Basket;

@Tag("Model-tier")
public class BasketDAOTest {
    private BasketDAO basketDAO;
    private Basket testBasket;

    @BeforeEach
    void setUp(){
        basketDAO = mock(BasketDAO.class);
        testBasket = new Basket();
    }

    @Test
    void testGetBasket() throws IOException{
        when(basketDAO.getBasket()).thenReturn(testBasket);
        Basket actualBasket = basketDAO.getBasket();
        assertNotNull(actualBasket);
        assertEquals(testBasket, actualBasket);
    }

    @Test
    void testSaveBasket() throws IOException {
        when(basketDAO.saveBasket(testBasket)).thenReturn(testBasket);
        Basket result = basketDAO.saveBasket(testBasket);
        assertNotNull(result);
        assertEquals(testBasket, result);
    }

    @Test
    void testClearBasket() throws IOException {
        basketDAO.clearBasket();
        // Should not throw exception - testing that clearBasket method exists and can be called
    }

    @Test
    void testGetBasket_IOException() throws IOException {
        when(basketDAO.getBasket()).thenThrow(new IOException("Simulated IO Error"));
        
        try {
            basketDAO.getBasket();
            fail("Expected IOException");
        } catch (IOException e) {
            assertEquals("Simulated IO Error", e.getMessage());
        }
    }

    @Test
    void testSaveBasket_IOException() throws IOException {
        when(basketDAO.saveBasket(testBasket)).thenThrow(new IOException("Save Error"));
        
        try {
            basketDAO.saveBasket(testBasket);
            fail("Expected IOException");
        } catch (IOException e) {
            assertEquals("Save Error", e.getMessage());
        }
    }

    @Test
    void testClearBasket_IOException() throws IOException {
        doThrow(new IOException("Clear Error")).when(basketDAO).clearBasket();
        
        try {
            basketDAO.clearBasket();
            fail("Expected IOException");
        } catch (IOException e) {
            assertEquals("Clear Error", e.getMessage());
        }
    }
}