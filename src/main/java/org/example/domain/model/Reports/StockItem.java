package org.example.domain.model.Reports;

public class StockItem {
    private String itemCode;
    private String name;
    private int qtyShelf;
    private int qtyStore;
    private int qtyMain;

    // Constructor to initialize the fields
    public StockItem(String itemCode, String name, int qtyShelf, int qtyStore, int qtyMain) {
        this.itemCode = itemCode;
        this.name = name;
        this.qtyShelf = qtyShelf;
        this.qtyStore = qtyStore;
        this.qtyMain = qtyMain;
    }

    // Getters and setters
    public String getItemCode() {
        return itemCode;
    }

    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getQtyShelf() {
        return qtyShelf;
    }

    public void setQtyShelf(int qtyShelf) {
        this.qtyShelf = qtyShelf;
    }

    public int getQtyStore() {
        return qtyStore;
    }

    public void setQtyStore(int qtyStore) {
        this.qtyStore = qtyStore;
    }

    public int getQtyMain() {
        return qtyMain;
    }

    public void setQtyMain(int qtyMain) {
        this.qtyMain = qtyMain;
    }

    @Override
    public String toString() {
        return "StockItem{" +
                "itemCode='" + itemCode + '\'' +
                ", name='" + name + '\'' +
                ", qtyShelf=" + qtyShelf +
                ", qtyStore=" + qtyStore +
                ", qtyMain=" + qtyMain +
                '}';
    }
}
