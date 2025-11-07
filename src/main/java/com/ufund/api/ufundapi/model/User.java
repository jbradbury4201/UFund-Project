package com.ufund.api.ufundapi.model;
import com.fasterxml.jackson.annotation.JsonProperty;
public class User {
    @JsonProperty("username") private String username;
    @JsonProperty("basket") private Basket basket;

    public User(String username){
        this.username = username;
        this.basket = new Basket();
    }

    public String getUsername() {
        return username;
    }

    

    public Basket getBasket() {
        return basket;
    }

    public void setBasket(Basket basket) {
        this.basket = basket;
    }
}
