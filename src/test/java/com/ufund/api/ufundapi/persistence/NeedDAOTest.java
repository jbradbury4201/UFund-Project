package com.ufund.api.ufundapi.persistence;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.ufund.api.ufundapi.model.Need;



@Tag("Model-tier")
public class NeedDAOTest {
    private NeedDAO needDAO;
    private Need testNeed;

    @BeforeEach
    void setUp(){
        needDAO = mock(NeedDAO.class);
        testNeed = new Need(1, "Food","Food",10);
    }

    @Test
    void testGetNeeds() throws IOException{
        Need[] expectedNeeds = { testNeed };
        when(needDAO.getNeeds()).thenReturn(expectedNeeds);
        Need[] actualNeeds = needDAO.getNeeds();
        assertNotNull(actualNeeds);
        assertEquals(1, actualNeeds.length);
        assertEquals("Food", actualNeeds[0].getName());
    }

    @Test
    void testGetNeedById() throws IOException {
        when(needDAO.getNeed(1)).thenReturn(testNeed);
        Need result = needDAO.getNeed(1);
        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("Food", result.getName());
    }    

    @Test
    void testFindNeeds() throws IOException {
        Need[] expected = { testNeed };
        when(needDAO.findNeedsByName("Food")).thenReturn(expected);
        Need[] result = needDAO.findNeedsByName("Food");
        assertEquals(1, result.length);
        assertTrue(result[0].getName().contains("Food"));
    }

    @Test
    void testCreateNeed() throws IOException {
        Need newNeed = new Need(0, "Coffee","Drink",15);
        when(needDAO.createNeed(newNeed)).thenReturn(testNeed);
        Need created = needDAO.createNeed(newNeed);
        assertNotNull(created);
        assertEquals("Food", created.getName());
        assertEquals(1, created.getId());
    }

    @Test
    void testUpdateNeed() throws IOException {
        Need updatedNeed = new Need(1, "Lemonade","Drink",20);
        when(needDAO.updateNeed(updatedNeed)).thenReturn(updatedNeed);
        Need result = needDAO.updateNeed(updatedNeed);
        assertNotNull(result);
        assertEquals("Lemonade", result.getName());
    }

    @Test
    void testDeleteNeed() throws IOException {
        when(needDAO.deleteNeed(1)).thenReturn(true);
        boolean deleted = needDAO.deleteNeed(1);
        assertTrue(deleted);
    }

    @Test
    void testDeleteNeedNotFound() throws IOException {
        when(needDAO.deleteNeed(999)).thenReturn(false);
        boolean deleted = needDAO.deleteNeed(999);
        assertFalse(deleted);
    }

    @Test
    void testCreateNeedIOException() throws IOException {
        Need newNeed = new Need(0, "ExceptionFood", "Food", 10);
        when(needDAO.createNeed(newNeed)).thenThrow(new IOException("Create failed"));
        
        try {
            needDAO.createNeed(newNeed);
            fail("Expected IOException");
        } catch (IOException e) {
            assertEquals("Create failed", e.getMessage());
        }
    }

    @Test
    void testUpdateNeedIOException() throws IOException {
        Need updatedNeed = new Need(1, "ExceptionLemonade", "Drink", 20);
        when(needDAO.updateNeed(updatedNeed)).thenThrow(new IOException("Update failed"));
        
        try {
            needDAO.updateNeed(updatedNeed);
            fail("Expected IOException");
        } catch (IOException e) {
            assertEquals("Update failed", e.getMessage());
        }
    }

    @Test
    void testDeleteNeedIOException() throws IOException {
        when(needDAO.deleteNeed(1)).thenThrow(new IOException("Delete failed"));
        
        try {
            needDAO.deleteNeed(1);
            fail("Expected IOException");
        } catch (IOException e) {
            assertEquals("Delete failed", e.getMessage());
        }
    }

    @Test
    void testFindNeedsIOException() throws IOException {
        when(needDAO.findNeedsByName("ExceptionFood")).thenThrow(new IOException("Find failed"));
        
        try {
            needDAO.findNeedsByName("ExceptionFood");
            fail("Expected IOException");
        } catch (IOException e) {
            assertEquals("Find failed", e.getMessage());
        }
    }

    @Test
    void testGetNeedsIOException() throws IOException {
        when(needDAO.getNeeds()).thenThrow(new IOException("GetNeeds failed"));
        
        try {
            needDAO.getNeeds();
            fail("Expected IOException");
        } catch (IOException e) {
            assertEquals("GetNeeds failed", e.getMessage());
        }
    }

    @Test
    void testGetNeedIOException() throws IOException {
        when(needDAO.getNeed(1)).thenThrow(new IOException("GetNeed failed"));
        
        try {
            needDAO.getNeed(1);
            fail("Expected IOException");
        } catch (IOException e) {
            assertEquals("GetNeed failed", e.getMessage());
        }
    }
}