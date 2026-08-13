package com.workshop.models;

public class Product {
    private String type;
    private int id;
    private String description;
    private int countOfProducts;
    private int coinCost;
    private int gemCost;

    public Product(int id, String type, String description, int countOfProducts, int coinCost, int gemCost) {
        this.id = id;
        this.type = type;
        this.description = description;
        this.countOfProducts = countOfProducts;
        this.coinCost = coinCost;
        this.gemCost = gemCost;
    }

    public String getType() { return type; }
    public int getId() { return id; }
    public int getCoinCost() { return coinCost; }
    public int getGemCost() { return gemCost; }
    public int getCountOfProducts() { return countOfProducts; }
    public String getDescription() {
        return description;
    }

    public String show() {
        return String.format("ID: %d | %s | %s | Cost: %d Coins, %d Gems | Gives: %d unit(s)",
                id, type, description, coinCost, gemCost, countOfProducts);
    }
}
