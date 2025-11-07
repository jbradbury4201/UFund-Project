package com.ufund.api.ufundapi.service;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.persistence.NeedDAO;

public class NeedServiceTest {

    private NeedService needService;
    private NeedDAO mockNeedDAO;
    private Need testNeed;

    @BeforeEach
    void setUp() {
        mockNeedDAO = mock(NeedDAO.class);
        needService = new NeedService(mockNeedDAO);
        testNeed = new Need(1, "Test Need", "Test Type", 10);
    }

    @Test
    void testGetAllNeeds() throws IOException {
        Need[] expectedNeeds = { testNeed };
        when(mockNeedDAO.getNeeds()).thenReturn(expectedNeeds);

        Need[] result = needService.getAllNeeds();

        assertNotNull(result);
        assertEquals(1, result.length);
        assertEquals(testNeed, result[0]);
        verify(mockNeedDAO, times(1)).getNeeds();
    }

    @Test
    void testGetNeedById() throws IOException {
        int needId = 1;
        when(mockNeedDAO.getNeed(needId)).thenReturn(testNeed);

        Need result = needService.getNeedById(needId);

        assertNotNull(result);
        assertEquals(testNeed, result);
        verify(mockNeedDAO, times(1)).getNeed(needId);
    }

    @Test
    void testGetNeedById_NotFound() throws IOException {
        int needId = 999;
        when(mockNeedDAO.getNeed(needId)).thenReturn(null);

        Need result = needService.getNeedById(needId);

        assertNull(result);
        verify(mockNeedDAO, times(1)).getNeed(needId);
    }

    @Test
    void testFindNeeds() throws IOException {
        String searchText = "Test";
        Need[] expectedNeeds = { testNeed };
        when(mockNeedDAO.findNeedsByName(searchText)).thenReturn(expectedNeeds);

        Need[] result = needService.findNeeds(searchText);

        assertNotNull(result);
        assertEquals(1, result.length);
        assertEquals(testNeed, result[0]);
        verify(mockNeedDAO, times(1)).findNeedsByName(searchText);
    }

    @Test
    void testCreateNeed() throws IOException {
        when(mockNeedDAO.createNeed(testNeed)).thenReturn(testNeed);

        Need result = needService.createNeed(testNeed);

        assertNotNull(result);
        assertEquals(testNeed, result);
        verify(mockNeedDAO, times(1)).createNeed(testNeed);
    }

    @Test
    void testUpdateNeed() throws IOException {
        when(mockNeedDAO.updateNeed(testNeed)).thenReturn(testNeed);

        Need result = needService.updateNeed(testNeed);

        assertNotNull(result);
        assertEquals(testNeed, result);
        verify(mockNeedDAO, times(1)).updateNeed(testNeed);
    }

    @Test
    void testDeleteNeed() throws IOException {
        int needId = 1;
        when(mockNeedDAO.deleteNeed(needId)).thenReturn(true);

        boolean result = needService.deleteNeed(needId);

        assertTrue(result);
        verify(mockNeedDAO, times(1)).deleteNeed(needId);
    }

    @Test
    void testDeleteNeed_NotFound() throws IOException {
        int needId = 999;
        when(mockNeedDAO.deleteNeed(needId)).thenReturn(false);

        boolean result = needService.deleteNeed(needId);

        assertFalse(result);
        verify(mockNeedDAO, times(1)).deleteNeed(needId);
    }

    @Test
    void testGetAllNeeds_IOException() throws IOException {
        when(mockNeedDAO.getNeeds()).thenThrow(new IOException("Simulated IO Error"));

        assertThrows(IOException.class, () -> {
            needService.getAllNeeds();
        });

        verify(mockNeedDAO, times(1)).getNeeds();
    }

    @Test
    void testGetNeedById_IOException() throws IOException {
        int needId = 1;
        when(mockNeedDAO.getNeed(needId)).thenThrow(new IOException("Simulated IO Error"));

        assertThrows(IOException.class, () -> {
            needService.getNeedById(needId);
        });

        verify(mockNeedDAO, times(1)).getNeed(needId);
    }

    @Test
    void testFindNeeds_IOException() throws IOException {
        String searchText = "Test";
        when(mockNeedDAO.findNeedsByName(searchText)).thenThrow(new IOException("Simulated IO Error"));

        assertThrows(IOException.class, () -> {
            needService.findNeeds(searchText);
        });

        verify(mockNeedDAO, times(1)).findNeedsByName(searchText);
    }

    @Test
    void testCreateNeed_IOException() throws IOException {
        when(mockNeedDAO.createNeed(testNeed)).thenThrow(new IOException("Simulated IO Error"));

        assertThrows(IOException.class, () -> {
            needService.createNeed(testNeed);
        });

        verify(mockNeedDAO, times(1)).createNeed(testNeed);
    }

    @Test
    void testUpdateNeed_IOException() throws IOException {
        when(mockNeedDAO.updateNeed(testNeed)).thenThrow(new IOException("Simulated IO Error"));

        assertThrows(IOException.class, () -> {
            needService.updateNeed(testNeed);
        });

        verify(mockNeedDAO, times(1)).updateNeed(testNeed);
    }

    @Test
    void testDeleteNeed_IOException() throws IOException {
        int needId = 1;
        when(mockNeedDAO.deleteNeed(needId)).thenThrow(new IOException("Simulated IO Error"));

        assertThrows(IOException.class, () -> {
            needService.deleteNeed(needId);
        });

        verify(mockNeedDAO, times(1)).deleteNeed(needId);
    }
}