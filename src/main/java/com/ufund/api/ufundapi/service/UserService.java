package com.ufund.api.ufundapi.service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;
import com.ufund.api.ufundapi.model.User;

@Service
public class UserService {
    private final Map<String, User> users = new ConcurrentHashMap<>();

    /**
     * Retrieve an existing user or create one if not found
     * The User constructor automatically initializes an empty basket
     */
    public User getOrCreateUser(String username) {
        return users.computeIfAbsent(username, User::new);
    }

    /**
     * Check if a user exists
     */
    public boolean userExists(String username) {
        return users.containsKey(username);
    }

    /**
     * Get a user (returns null if doesn't exist)
     */
    public User getUser(String username) {
        return users.get(username);
    }

    /**
     * Remove a user (if needed for delete functionality)
     */
    public boolean removeUser(String username) {
        return users.remove(username) != null;
    }
}