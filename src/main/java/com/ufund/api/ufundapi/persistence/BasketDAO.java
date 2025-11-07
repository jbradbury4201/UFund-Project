package com.ufund.api.ufundapi.persistence;
import com.ufund.api.ufundapi.model.Basket;
import java.io.IOException;

public interface BasketDAO {
    /**
     * Retrieves the current basket.
     * @return the Basket
     * @throws IOException if there is an issue reading from storage
     */
    Basket getBasket() throws IOException;

    /**
     * Saves the current basket to storage.
     * @param basket the Basket to save
     * @return the saved Basket
     * @throws IOException if there is an issue writing to storage
     */
    Basket saveBasket(Basket basket) throws IOException;

    /**
     * Clears the basket (empties it and persists).
     * @throws IOException if there is an issue writing to storage
     */
    void clearBasket() throws IOException;
}
