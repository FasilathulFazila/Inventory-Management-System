package model;

public class Product {

    private int id;
    private String name;
    private String category;
    private int quantity;
 

    public Product(int id, String name, String category, int quantity) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.quantity = quantity;
      
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public int getQuantity() { return quantity; }
  

    @Override
    public String toString() {
        return id + " | " + name + " | " + category +
               " | Qty: " + quantity ;
    }
}
