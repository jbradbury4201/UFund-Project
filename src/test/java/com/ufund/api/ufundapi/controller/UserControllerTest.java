package com.ufund.api.ufundapi.controller;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.ufund.api.ufundapi.model.Basket;
import com.ufund.api.ufundapi.model.User;
import com.ufund.api.ufundapi.service.BasketService;
import com.ufund.api.ufundapi.service.UserService;

public class UserControllerTest {

    // ---------- GET /user/{username} ----------
    @Test
    public void testGetUser_OK() throws IOException {
        String username = "testuser";
        User mockUser = new User(username);
        Basket mockBasket = new Basket();
        UserService mockUserService = mock(UserService.class);
        BasketService mockBasketService = mock(BasketService.class);
        
        when(mockUserService.getOrCreateUser(username)).thenReturn(mockUser);
        when(mockBasketService.getBasket(username)).thenReturn(mockBasket);

        UserController userController = new UserController(mockUserService, mockBasketService);
        ResponseEntity<User> response = userController.getUser(username);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(username, response.getBody().getUsername());
        assertEquals(mockBasket, response.getBody().getBasket());
        verify(mockUserService, times(1)).getOrCreateUser(username);
        verify(mockBasketService, times(1)).getBasket(username);
    }

    @Test
    public void testGetUser_BasketIOException() throws IOException {
        String username = "testuser";
        User mockUser = new User(username);
        UserService mockUserService = mock(UserService.class);
        BasketService mockBasketService = mock(BasketService.class);
        
        when(mockUserService.getOrCreateUser(username)).thenReturn(mockUser);
        when(mockBasketService.getBasket(username)).thenThrow(new IOException("Simulated IO Error"));

        UserController userController = new UserController(mockUserService, mockBasketService);
        ResponseEntity<User> response = userController.getUser(username);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(mockUserService, times(1)).getOrCreateUser(username);
        verify(mockBasketService, times(1)).getBasket(username);
    }

    @Test
    public void testGetUser_UserServiceException() throws IOException {
        String username = "testuser";
        UserService mockUserService = mock(UserService.class);
        BasketService mockBasketService = mock(BasketService.class);
        
        when(mockUserService.getOrCreateUser(username)).thenThrow(new RuntimeException("Simulated Error"));

        UserController userController = new UserController(mockUserService, mockBasketService);
        ResponseEntity<User> response = userController.getUser(username);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(mockUserService, times(1)).getOrCreateUser(username);
        verify(mockBasketService, never()).getBasket(username);
    }

    // ---------- POST /user ----------
    @Test
    public void testCreateUser_OK() throws IOException {
        String username = "newuser";
        User inputUser = new User(username);
        User mockCreatedUser = new User(username);
        Basket mockBasket = new Basket();
        UserService mockUserService = mock(UserService.class);
        BasketService mockBasketService = mock(BasketService.class);
        
        when(mockUserService.getOrCreateUser(username)).thenReturn(mockCreatedUser);
        when(mockBasketService.getBasket(username)).thenReturn(mockBasket);

        UserController userController = new UserController(mockUserService, mockBasketService);
        ResponseEntity<User> response = userController.createUser(inputUser);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(username, response.getBody().getUsername());
        assertEquals(mockBasket, response.getBody().getBasket());
        verify(mockUserService, times(1)).getOrCreateUser(username);
        verify(mockBasketService, times(1)).getBasket(username);
    }

    @Test
    public void testCreateUser_EmptyUsername() throws IOException {
        User inputUser = new User("");
        UserService mockUserService = mock(UserService.class);
        BasketService mockBasketService = mock(BasketService.class);

        UserController userController = new UserController(mockUserService, mockBasketService);
        ResponseEntity<User> response = userController.createUser(inputUser);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(mockUserService, never()).getOrCreateUser(anyString());
        verify(mockBasketService, never()).getBasket(anyString());
    }

    @Test
    public void testCreateUser_NullUsername() throws IOException {
        UserService mockUserService = mock(UserService.class);
        BasketService mockBasketService = mock(BasketService.class);

        UserController userController = new UserController(mockUserService, mockBasketService);
        
        // Create a user object that would have null username after construction
        User inputUser = mock(User.class);
        when(inputUser.getUsername()).thenReturn(null);
        
        ResponseEntity<User> response = userController.createUser(inputUser);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(mockUserService, never()).getOrCreateUser(anyString());
        verify(mockBasketService, never()).getBasket(anyString());
    }

    @Test
    public void testCreateUser_WhitespaceUsername() throws IOException {
        User inputUser = new User("   ");
        UserService mockUserService = mock(UserService.class);
        BasketService mockBasketService = mock(BasketService.class);

        UserController userController = new UserController(mockUserService, mockBasketService);
        ResponseEntity<User> response = userController.createUser(inputUser);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(mockUserService, never()).getOrCreateUser(anyString());
        verify(mockBasketService, never()).getBasket(anyString());
    }

    @Test
    public void testCreateUser_BasketIOException() throws IOException {
        String username = "newuser";
        User inputUser = new User(username);
        User mockCreatedUser = new User(username);
        UserService mockUserService = mock(UserService.class);
        BasketService mockBasketService = mock(BasketService.class);
        
        when(mockUserService.getOrCreateUser(username)).thenReturn(mockCreatedUser);
        when(mockBasketService.getBasket(username)).thenThrow(new IOException("Simulated IO Error"));

        UserController userController = new UserController(mockUserService, mockBasketService);
        ResponseEntity<User> response = userController.createUser(inputUser);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(mockUserService, times(1)).getOrCreateUser(username);
        verify(mockBasketService, times(1)).getBasket(username);
    }

    @Test
    public void testCreateUser_UserServiceException() throws IOException {
        String username = "newuser";
        User inputUser = new User(username);
        UserService mockUserService = mock(UserService.class);
        BasketService mockBasketService = mock(BasketService.class);
        
        when(mockUserService.getOrCreateUser(username)).thenThrow(new RuntimeException("Simulated Error"));

        UserController userController = new UserController(mockUserService, mockBasketService);
        ResponseEntity<User> response = userController.createUser(inputUser);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        verify(mockUserService, times(1)).getOrCreateUser(username);
        verify(mockBasketService, never()).getBasket(username);
    }
}