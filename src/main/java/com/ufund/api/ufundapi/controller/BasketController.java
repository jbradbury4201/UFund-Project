package com.ufund.api.ufundapi.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.io.IOException;

import com.ufund.api.ufundapi.model.Basket;
import com.ufund.api.ufundapi.service.BasketService;

@RestController
@RequestMapping("/user")
public class BasketController {
    @Autowired
    private final BasketService basketService;

    public BasketController(BasketService basketService) {
        this.basketService = basketService;
    }

    @GetMapping("/{username}/basket")
    public ResponseEntity<Basket> getBasket(@PathVariable String username) {
        try {
            return new ResponseEntity<>(basketService.getBasket(username), HttpStatus.OK);
        } catch (IOException e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/{username}/basket/add")
    public ResponseEntity<?> addItem(
            @PathVariable String username,
            @RequestBody AddItemRequest request) {
        try {
            Basket updated = basketService.addItem(username, request.getNeedId(), request.getQuantity());
            return new ResponseEntity<>(updated, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        } catch (IOException e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/{username}/basket/remove/{needId}")
    public ResponseEntity<Basket> removeItem(@PathVariable String username, @PathVariable int needId) {
        try {
            Basket updated = basketService.removeItem(username, needId);
            return new ResponseEntity<>(updated, HttpStatus.OK);
        } catch (IOException e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/{username}/basket/update/{needId}")
    public ResponseEntity<Basket> updateItemQuantity(
            @PathVariable String username,
            @PathVariable int needId,
            @RequestParam int quantity) {
        try {
            Basket updated = basketService.updateItemQuantity(username, needId, quantity);
            return new ResponseEntity<>(updated, HttpStatus.OK);
        } catch (IOException e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping("/{username}/basket/clear")
    public ResponseEntity<Void> clearBasket(@PathVariable String username) {
        try {
            basketService.clearBasket(username);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (IOException e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Request class for adding items to basket
     * Matches JSON format: {"needId": 8, "quantity": 5}
     */
    public static class AddItemRequest {
        private int needId;
        private int quantity;

        public int getNeedId() {
            return needId;
        }

        public void setNeedId(int needId) {
            this.needId = needId;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }
    }
}