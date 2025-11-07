package com.ufund.api.ufundapi.persistence;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufund.api.ufundapi.model.Basket;

/**
 * Handles reading and writing user baskets to basket.json
 */
@Component
public class BasketFileDAO {
    private static final Logger LOG = Logger.getLogger(BasketFileDAO.class.getName());

    private final ObjectMapper objectMapper;
    private final String filename;
    private Map<String, Basket> baskets;

    public BasketFileDAO(@Value("${basket.file}") String filename, ObjectMapper objectMapper) throws IOException {
        this.filename = filename;
        this.objectMapper = objectMapper;
        load();
    }

    /**
     * Loads baskets from basket.json into memory.
     */
    private synchronized void load() throws IOException {
        File file = new File(filename);
        if (file.exists() && file.length() > 0) {
            baskets = objectMapper.readValue(file, new TypeReference<Map<String, Basket>>() {});
        } else {
            baskets = new ConcurrentHashMap<>();
        }
        LOG.info("Loaded " + baskets.size() + " baskets from " + filename);
    }

    /**
     * Saves current baskets to basket.json.
     */
    private synchronized void save() throws IOException {
        objectMapper.writerWithDefaultPrettyPrinter().writeValue(new File(filename), baskets);
    }

    /**
     * Retrieves the basket for a given user (creates new if not exists).
     */
    public synchronized Basket getBasket(String username) throws IOException {
        Basket basket = baskets.get(username);
        if (basket == null) {
            basket = new Basket();
            baskets.put(username, basket);
            save();
        }
        return basket;
    }

    /**
     * Updates (replaces) a user's basket and saves to file.
     */
    public synchronized Basket updateBasket(String username, Basket basket) throws IOException {
        baskets.put(username, basket);
        save();
        return basket;
    }

    /**
     * Clears a user's basket.
     */
    public synchronized void clearBasket(String username) throws IOException {
        baskets.remove(username);
        save();
    }
}
