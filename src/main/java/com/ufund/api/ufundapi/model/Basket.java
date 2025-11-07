package com.ufund.api.ufundapi.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Basket {
    private static final Logger LOG = Logger.getLogger(Basket.class.getName());

    @JsonProperty("items")
    private List<BasketItem> items;

    public Basket() {
        this.items = new ArrayList<>();
    }

    public List<BasketItem> getItems() {
        return items;
    }

    public void setItems(List<BasketItem> items) {
        this.items = items;
    }

    public BasketItem findItem(int id) {
        for (BasketItem c : items) {
            if (c.getNeed().getId() == id) {
                return c;
            }
        }
        return null;
    }

    public void addNeed(Need need, int quantityRequested) {
        if (quantityRequested <= 0) {
            LOG.warning("Quantity requested must be greater than zero.");
            return;
        }

        Optional<BasketItem> existing = items.stream()
                .filter(n -> n.getNeed().getId() == need.getId())
                .findFirst();

        if (existing.isPresent()) {
            int newQuantity = existing.get().getQuantityRequested() + quantityRequested;
            existing.get().setQuantityRequested(newQuantity);
        } else {
            items.add(new BasketItem(need, quantityRequested));
        }
    }

    public void removeNeed(int needId) {
        items.removeIf(n -> n.getNeed().getId() == needId);
    }

    public void updateQuantity(int needId, int newQuantity) {
        if (newQuantity <= 0) {
            LOG.warning("Cannot set zero or negative quantity for need ID: " + needId);
            return;
        }
        Optional<BasketItem> existing = items.stream()
                .filter(c -> c.getNeed().getId() == needId)
                .findFirst();

        if (existing.isPresent()) {
            existing.get().setQuantityRequested(newQuantity);
        } else {
            LOG.warning("Need with ID: " + needId + " not found in Basket.");
        }
    }

    public int getTotalRequestedItems() {
        return items.stream()
                .mapToInt(BasketItem::getQuantityRequested)
                .sum();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Basket:\n");
        for (BasketItem c : items) {
            Need n = c.getNeed();
            sb.append(String.format(" - ID: %d, Name: %s, Type: %s, Quantity Requested: %d%n",
                    n.getId(), n.getName(), n.getType(), c.getQuantityRequested()));
        }
        return sb.toString();
    }

    public static class BasketItem {
        @JsonProperty("need")
        private Need need;

        @JsonProperty("quantityRequested")
        private int quantityRequested;

        // Default constructor for Jackson deserialization
        public BasketItem() {
        }

        public BasketItem(Need need, int quantityRequested) {
            this.need = need;
            this.quantityRequested = quantityRequested;
        }

        public Need getNeed() {
            return need;
        }

        public void setNeed(Need need) {
            this.need = need;
        }

        public int getQuantityRequested() {
            return quantityRequested;
        }

        public void setQuantityRequested(int quantityRequested) {
            this.quantityRequested = quantityRequested;
        }
    }
}
