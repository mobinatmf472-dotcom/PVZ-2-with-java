package models;

public class Product {
    private String type;
    private int id;
    private Object object; // می‌تواند Pot یا Plant باشد
    private int countOfProducts;
    private int coinCost;
    private int gemCost;
    private int coolDown;

    public Product(String type, int id, Object object, int countOfProducts, int coinCost, int gemCost) {
        this.type = type;
        this.id = id;
        this.object = object;
        this.countOfProducts = countOfProducts;
        this.coinCost = coinCost;
        this.gemCost = gemCost;
    }

    public Object getObject() { return object; }
    public void setObject(Object object) { this.object = object; }
    public String getType() { return type; }
    public int getId() { return id; }
    public int getCoinCost() { return coinCost; }
    public int getGemCost() { return gemCost; }
    public int getCountOfProducts() { return countOfProducts; }

    public String show() {
        return "ID: " + id + " | Type: " + type + " | Coin Cost: " + coinCost + " | Gem Cost: " + gemCost;
    }
}