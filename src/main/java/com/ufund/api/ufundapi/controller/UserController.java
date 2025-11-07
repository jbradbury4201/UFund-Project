package com.ufund.api.ufundapi.controller;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ufund.api.ufundapi.model.User;
import com.ufund.api.ufundapi.model.Basket;
import com.ufund.api.ufundapi.service.UserService;
import com.ufund.api.ufundapi.service.BasketService;

@RestController
@RequestMapping("user")
public class UserController {
    private static final Logger LOG = Logger.getLogger(UserController.class.getName());
    private final UserService userService;
    private final BasketService basketService;

    public UserController(UserService userService, BasketService basketService) {
        this.userService = userService;
        this.basketService = basketService;
    }

    /**
     * Get or create a user with their basket
     * GET /user/{username}
     * Returns the User object which includes their basket reference
     */
    @GetMapping("/{username}")
    public ResponseEntity<User> getUser(@PathVariable String username) {
        LOG.info("GET /user/" + username);
        try {
            User user = userService.getOrCreateUser(username);
            // Load the user's basket from persistence
            Basket basket = basketService.getBasket(username);
            user.setBasket(basket);
            return new ResponseEntity<>(user, HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, "Error retrieving user basket", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error retrieving user", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Create a new user
     * POST /user
     * Body: User object with username
     */
    @PostMapping("")
    public ResponseEntity<User> createUser(@RequestBody User user) {
        LOG.info("POST /user - Creating user: " + user.getUsername());
        try {
            if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
                LOG.warning("Username cannot be empty");
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }
            
            User createdUser = userService.getOrCreateUser(user.getUsername());
            // Load the user's basket (will be empty for new users)
            Basket basket = basketService.getBasket(user.getUsername());
            createdUser.setBasket(basket);
            
            return new ResponseEntity<>(createdUser, HttpStatus.CREATED);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, "Error creating user basket", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error creating user", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}