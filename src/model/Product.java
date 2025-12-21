package model;

public class Product {

    private int id;
    private String name;
    private String category;
    private int quantity;

    // Constructor
    public Product(int id, String name, String category, int quantity) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
    }

    // -------- GETTERS --------
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public int getQuantity() {
        return quantity;
    }

    // -------- SETTER (THIS FIXES YOUR ERROR) --------
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    // -------- DISPLAY --------
    @Override
    public String toString() {
        return id + " | " + name + " | " + category + " | " + quantity;
    }
}
