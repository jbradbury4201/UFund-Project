package com.ufund.api.ufundapi.service;

import java.io.IOException;
import java.util.logging.Logger;

import org.springframework.stereotype.Service;

import com.ufund.api.ufundapi.model.Basket;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.persistence.BasketFileDAO;
import com.ufund.api.ufundapi.persistence.NeedDAO;

@Service
public class BasketService {
    private static final Logger LOG = Logger.getLogger(BasketService.class.getName());

    private final BasketFileDAO basketFileDAO;
    private final NeedDAO needDAO;

    public BasketService(BasketFileDAO basketFileDAO, NeedDAO needDAO) {
        this.basketFileDAO = basketFileDAO;
        this.needDAO = needDAO;
    }

    public Basket getBasket(String username) throws IOException {
        return basketFileDAO.getBasket(username);
    }

    public Basket addItem(String username, int needId, int quantity) throws IOException {
        Need existingNeed = needDAO.getNeed(needId);
        if (existingNeed == null) {
            throw new IllegalArgumentException("Need with ID " + needId + " does not exist");
        }

        Basket basket = basketFileDAO.getBasket(username);
        basket.addNeed(existingNeed, quantity);
        basketFileDAO.updateBasket(username, basket);
        LOG.info("Added Need ID " + needId + " x" + quantity + " to " + username + "'s basket");
        return basket;
    }   

    public Basket removeItem(String username, int needId) throws IOException {
        Basket basket = basketFileDAO.getBasket(username);
        basket.removeNeed(needId);
        basketFileDAO.updateBasket(username, basket);
        return basket;
    }

    public Basket updateItemQuantity(String username, int needId, int quantity) throws IOException {
        Basket basket = basketFileDAO.getBasket(username);
        basket.updateQuantity(needId, quantity);
        basketFileDAO.updateBasket(username, basket);
        return basket;
    }

    public void clearBasket(String username) throws IOException {
        basketFileDAO.clearBasket(username);
        LOG.info("Cleared basket for " + username);
    }
}
