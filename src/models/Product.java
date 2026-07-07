package models;

import models.gameModels.entities.Entity;

public class Product {
    public Product(String type, int id, Object object) {

    }

    public Object getObject() {
        return object;
    }

    public void setEntity(Object object) {
        this.object = object;
    }

    // product factory

    private Object object;
    private String type;
    private int id;
    private int purchase;
    private int coolDown;

    public String show(){
        return "type: " + type;
    }
}
