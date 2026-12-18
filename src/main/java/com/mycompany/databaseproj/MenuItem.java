
package com.mycompany.databaseproj;

import java.math.BigDecimal;

public class MenuItem {

    private int id;
    private String name;
    private BigDecimal price;
    private boolean isFood;
    private boolean available;
    private String imagePath;

    public MenuItem(int id, String name, BigDecimal price,
                    boolean isFood, boolean available, String imagePath) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.isFood = isFood;
        this.available = available;
        this.imagePath = imagePath;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public boolean isFood() {
        return isFood;
    }

    public void setFood(boolean food) {
        isFood = food;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
}
