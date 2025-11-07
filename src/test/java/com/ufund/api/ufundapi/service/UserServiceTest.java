package com.ufund.api.ufundapi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.ufund.api.ufundapi.model.User;

public class UserServiceTest {

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService();
    }

    @Test
    void testGetOrCreateUser_NewUser() {
        String username = "newuser";
        
        User result = userService.getOrCreateUser(username);
        
        assertNotNull(result);
        assertEquals(username, result.getUsername());
    }

    @Test
    void testGetOrCreateUser_ExistingUser() {
        String username = "existinguser";
        
        User firstCall = userService.getOrCreateUser(username);
        User secondCall = userService.getOrCreateUser(username);
        
        assertNotNull(firstCall);
        assertNotNull(secondCall);
        assertSame(firstCall, secondCall); // Should return the same instance
        assertEquals(username, secondCall.getUsername());
    }

    @Test
    void testUserExists_UserExists() {
        String username = "testuser";
        userService.getOrCreateUser(username);
        
        boolean result = userService.userExists(username);
        
        assertTrue(result);
    }

    @Test
    void testUserExists_UserDoesNotExist() {
        String username = "nonexistentuser";
        
        boolean result = userService.userExists(username);
        
        assertFalse(result);
    }

    @Test
    void testGetUser_UserExists() {
        String username = "testuser";
        User created = userService.getOrCreateUser(username);
        
        User result = userService.getUser(username);
        
        assertNotNull(result);
        assertSame(created, result);
        assertEquals(username, result.getUsername());
    }

    @Test
    void testGetUser_UserDoesNotExist() {
        String username = "nonexistentuser";
        
        User result = userService.getUser(username);
        
        assertNull(result);
    }

    @Test
    void testRemoveUser_UserExists() {
        String username = "testuser";
        userService.getOrCreateUser(username);
        
        boolean result = userService.removeUser(username);
        
        assertTrue(result);
        assertFalse(userService.userExists(username));
        assertNull(userService.getUser(username));
    }

    @Test
    void testRemoveUser_UserDoesNotExist() {
        String username = "nonexistentuser";
        
        boolean result = userService.removeUser(username);
        
        assertFalse(result);
    }

    @Test
    void testMultipleUsers() {
        String user1 = "user1";
        String user2 = "user2";
        
        User firstUser = userService.getOrCreateUser(user1);
        User secondUser = userService.getOrCreateUser(user2);
        
        assertNotNull(firstUser);
        assertNotNull(secondUser);
        assertNotSame(firstUser, secondUser);
        assertEquals(user1, firstUser.getUsername());
        assertEquals(user2, secondUser.getUsername());
        
        assertTrue(userService.userExists(user1));
        assertTrue(userService.userExists(user2));
    }
}