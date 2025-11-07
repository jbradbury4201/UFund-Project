package com.ufund.api.ufundapi.controller;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.persistence.NeedDAO;

public class NeedControllerTest {

    // ---------- GET /needs/{id} ----------
    @Test
    public void testGetNeed_OK() throws IOException {
        int needId = 1;
        Need mockNeed = mock(Need.class);
        NeedDAO mockNeedDao = mock(NeedDAO.class);
        when(mockNeedDao.getNeed(needId)).thenReturn(mockNeed);

        NeedController needController = new NeedController(mockNeedDao);
        ResponseEntity<Need> response = needController.getNeed(needId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockNeed, response.getBody());
        verify(mockNeedDao, times(1)).getNeed(needId);
    }

    @Test
    public void testGetNeed_NotFound() throws IOException {
        int needId = 99;
        NeedDAO mockNeedDao = mock(NeedDAO.class);
        when(mockNeedDao.getNeed(needId)).thenReturn(null);

        NeedController needController = new NeedController(mockNeedDao);
        ResponseEntity<Need> response = needController.getNeed(needId);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(mockNeedDao, times(1)).getNeed(needId);
    }

    @Test
    public void testGetNeed_InternalServerError() throws IOException {
        int needId = 5;
        NeedDAO mockNeedDao = mock(NeedDAO.class);
        when(mockNeedDao.getNeed(needId)).thenThrow(new IOException("Simulated IO Error"));

        NeedController needController = new NeedController(mockNeedDao);
        ResponseEntity<Need> response = needController.getNeed(needId);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(mockNeedDao, times(1)).getNeed(needId);
    }

    // ---------- GET /needs ----------
    @Test
    public void testGetNeeds_OK() throws IOException {
        Need[] mockNeeds = new Need[2];
        NeedDAO mockNeedDao = mock(NeedDAO.class);
        when(mockNeedDao.getNeeds()).thenReturn(mockNeeds);

        NeedController needController = new NeedController(mockNeedDao);
        ResponseEntity<Need[]> response = needController.getNeeds();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockNeeds, response.getBody());
        verify(mockNeedDao, times(1)).getNeeds();
    }

    @Test
    public void testGetNeeds_InternalServerError() throws IOException {
        NeedDAO mockNeedDao = mock(NeedDAO.class);
        when(mockNeedDao.getNeeds()).thenThrow(new IOException("Simulated IO Error"));

        NeedController needController = new NeedController(mockNeedDao);
        ResponseEntity<Need[]> response = needController.getNeeds();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(mockNeedDao, times(1)).getNeeds();
    }

    // ---------- GET /needs/?name= ----------
    @Test
    public void testSearchNeed_OK() throws IOException {
        String name = "water";
        Need[] mockNeeds = new Need[1];
        NeedDAO mockNeedDao = mock(NeedDAO.class);
        when(mockNeedDao.findNeedsByName(name)).thenReturn(mockNeeds);

        NeedController needController = new NeedController(mockNeedDao);
        ResponseEntity<Need[]> response = needController.searchNeed(name, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockNeeds, response.getBody());
        verify(mockNeedDao, times(1)).findNeedsByName(name);
    }

    @Test
    public void testSearchNeed_InternalServerError() throws IOException {
        String name = "food";
        NeedDAO mockNeedDao = mock(NeedDAO.class);
        when(mockNeedDao.findNeedsByName(name)).thenThrow(new IOException("Simulated IO Error"));

        NeedController needController = new NeedController(mockNeedDao);
        ResponseEntity<Need[]> response = needController.searchNeed(name, null);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(mockNeedDao, times(1)).findNeedsByName(name);
    }

    @Test
    public void testSearchNeed_ByTypeOnly_OK() throws IOException {
        String type = "Medical";
        Need[] mockNeeds = new Need[2];
        NeedDAO mockNeedDao = mock(NeedDAO.class);
        when(mockNeedDao.findNeedsByType(type)).thenReturn(mockNeeds);

        NeedController needController = new NeedController(mockNeedDao);
        ResponseEntity<Need[]> response = needController.searchNeed(null, type);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockNeeds, response.getBody());
        verify(mockNeedDao, times(1)).findNeedsByType(type);
    }

    @Test
    public void testSearchNeed_ByTypeOnly_InternalServerError() throws IOException {
        String type = "Food";
        NeedDAO mockNeedDao = mock(NeedDAO.class);
        when(mockNeedDao.findNeedsByType(type)).thenThrow(new IOException("Simulated IO Error"));

        NeedController needController = new NeedController(mockNeedDao);
        ResponseEntity<Need[]> response = needController.searchNeed(null, type);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(mockNeedDao, times(1)).findNeedsByType(type);
    }

    @Test
    public void testSearchNeed_ByNameAndType_OK() throws IOException {
        String name = "Emergency";
        String type = "Medical";
        Need[] mockNeeds = new Need[1];
        NeedDAO mockNeedDao = mock(NeedDAO.class);
        when(mockNeedDao.findNeedsByNameAndType(name, type)).thenReturn(mockNeeds);

        NeedController needController = new NeedController(mockNeedDao);
        ResponseEntity<Need[]> response = needController.searchNeed(name, type);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockNeeds, response.getBody());
        verify(mockNeedDao, times(1)).findNeedsByNameAndType(name, type);
    }

    @Test
    public void testSearchNeed_ByNameAndType_InternalServerError() throws IOException {
        String name = "Kit";
        String type = "Emergency";
        NeedDAO mockNeedDao = mock(NeedDAO.class);
        when(mockNeedDao.findNeedsByNameAndType(name, type)).thenThrow(new IOException("Simulated IO Error"));

        NeedController needController = new NeedController(mockNeedDao);
        ResponseEntity<Need[]> response = needController.searchNeed(name, type);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(mockNeedDao, times(1)).findNeedsByNameAndType(name, type);
    }

    // ---------- POST /needs ----------
    @Test
    public void testCreateNeed_Created() throws IOException {
        Need mockNeed = mock(Need.class);
        NeedDAO mockNeedDao = mock(NeedDAO.class);
        when(mockNeedDao.createNeed(mockNeed)).thenReturn(mockNeed);

        NeedController needController = new NeedController(mockNeedDao);
        ResponseEntity<Need> response = needController.createNeed(mockNeed);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(mockNeed, response.getBody());
        verify(mockNeedDao, times(1)).createNeed(mockNeed);
    }

    @Test
    public void testCreateNeed_Conflict() throws IOException {
        Need mockNeed = mock(Need.class);
        NeedDAO mockNeedDao = mock(NeedDAO.class);
        when(mockNeedDao.createNeed(mockNeed)).thenReturn(null);

        NeedController needController = new NeedController(mockNeedDao);
        ResponseEntity<Need> response = needController.createNeed(mockNeed);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        verify(mockNeedDao, times(1)).createNeed(mockNeed);
    }

    @Test
    public void testCreateNeed_InternalServerError() throws IOException {
        Need mockNeed = mock(Need.class);
        NeedDAO mockNeedDao = mock(NeedDAO.class);
        when(mockNeedDao.createNeed(mockNeed)).thenThrow(new IOException("Simulated IO Error"));

        NeedController needController = new NeedController(mockNeedDao);
        ResponseEntity<Need> response = needController.createNeed(mockNeed);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(mockNeedDao, times(1)).createNeed(mockNeed);
    }

    // ---------- PUT /needs ----------
    @Test
    public void testUpdateNeed_OK() throws IOException {
        Need mockNeed = mock(Need.class);
        NeedDAO mockNeedDao = mock(NeedDAO.class);
        when(mockNeedDao.updateNeed(mockNeed)).thenReturn(mockNeed);

        NeedController needController = new NeedController(mockNeedDao);
        ResponseEntity<Need> response = needController.updateNeed(mockNeed);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(mockNeed, response.getBody());
        verify(mockNeedDao, times(1)).updateNeed(mockNeed);
    }

    @Test
    public void testUpdateNeed_NotFound() throws IOException {
        Need mockNeed = mock(Need.class);
        NeedDAO mockNeedDao = mock(NeedDAO.class);
        when(mockNeedDao.updateNeed(mockNeed)).thenReturn(null);

        NeedController needController = new NeedController(mockNeedDao);
        ResponseEntity<Need> response = needController.updateNeed(mockNeed);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(mockNeedDao, times(1)).updateNeed(mockNeed);
    }

    @Test
    public void testUpdateNeed_InternalServerError() throws IOException {
        Need mockNeed = mock(Need.class);
        NeedDAO mockNeedDao = mock(NeedDAO.class);
        when(mockNeedDao.updateNeed(mockNeed)).thenThrow(new IOException("Simulated IO Error"));

        NeedController needController = new NeedController(mockNeedDao);
        ResponseEntity<Need> response = needController.updateNeed(mockNeed);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(mockNeedDao, times(1)).updateNeed(mockNeed);
    }

    // ---------- DELETE /needs/{id} ----------
    @Test
    public void testDeleteNeed_OK() throws IOException {
        int needId = 1;
        NeedDAO mockNeedDao = mock(NeedDAO.class);
        when(mockNeedDao.deleteNeed(needId)).thenReturn(true);

        NeedController needController = new NeedController(mockNeedDao);
        ResponseEntity<Need> response = needController.deleteNeed(needId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(mockNeedDao, times(1)).deleteNeed(needId);
    }

    @Test
    public void testDeleteNeed_NotFound() throws IOException {
        int needId = 99;
        NeedDAO mockNeedDao = mock(NeedDAO.class);
        when(mockNeedDao.deleteNeed(needId)).thenReturn(false);

        NeedController needController = new NeedController(mockNeedDao);
        ResponseEntity<Need> response = needController.deleteNeed(needId);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(mockNeedDao, times(1)).deleteNeed(needId);
    }

    @Test
    public void testDeleteNeed_InternalServerError() throws IOException {
        int needId = 5;
        NeedDAO mockNeedDao = mock(NeedDAO.class);
        when(mockNeedDao.deleteNeed(needId)).thenThrow(new IOException("Simulated IO Error"));

        NeedController needController = new NeedController(mockNeedDao);
        ResponseEntity<Need> response = needController.deleteNeed(needId);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(mockNeedDao, times(1)).deleteNeed(needId);
    }
}
