package org.example.domain.model;

public class Item {
    private final String code;
    private final String name;
    private final double price;
    private final int restockLevel;

    public Item(String code, String name, double price, int restockLevel) {
        this.code = code;
        this.name = name;
        this.price = price;
        this.restockLevel = restockLevel;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getRestockLevel() {
        return restockLevel;
    }

    @Override
    public String toString() {
        return "Item{" +
                "code='" + code + '\'' +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", restockLevel=" + restockLevel +
                '}';
    }
}
