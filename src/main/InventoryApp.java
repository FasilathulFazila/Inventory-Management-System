package main;

import java.sql.*;
import java.util.*;
import model.Product;

public class InventoryApp {

    static Scanner sc = new Scanner(System.in);
    static ArrayList<Product> products = new ArrayList<>();

    public static void main(String[] args) {

        while (true) {
            String tableName = selectInventoryTable();
            if (tableName == null) {
                System.out.println("Exiting Inventory System...");
                return;
            }

            // Load products from DB into ArrayList
            loadProducts(tableName);

            // Show alerts
            switch (tableName) {
                case "raw_materials" -> checkLowStockRawMaterials();
                case "wip_products" -> checkWIPDelayAlert();
                case "finished_goods" -> checkFinishedGoodsOverstockAlert();
                case "mro_supplies" -> checkMROCriticalAlert();
            }

            while (true) {
                printMenu(tableName);

                System.out.print("Choose option: ");
                int choice = sc.nextInt();
                sc.nextLine(); // consume newline

                if (tableName.equals("raw_materials")) {
                    switch (choice) {
                        case 1 -> addProduct(tableName);
                        case 2 -> viewProducts();
                        case 3 -> viewRawMaterialsSorted();
                        case 4 -> updateProductQuantity(tableName);
                        case 5 -> deleteProduct(tableName);
                        case 6 -> { break; }
                        default -> System.out.println("Invalid choice");
                    }
                    if (choice == 6) break;
                } else {
                    switch (choice) {
                        case 1 -> addProduct(tableName);
                        case 2 -> viewProducts();
                        case 3 -> updateProductQuantity(tableName);
                        case 4 -> deleteProduct(tableName);
                        case 5 -> { break; }
                        default -> System.out.println("Invalid choice");
                    }
                    if (choice == 5) break;
                }
            }
        }
    }

    // ---------------- MENU ----------------
    static void printMenu(String tableName) {
        System.out.println("\n----------Please choose an operation to manage-----------");
        if (tableName.equals("raw_materials")) {
            System.out.println("1. Add Product");
            System.out.println("2. View Products");
            System.out.println("3. View Products (Low → High Stock)");
            System.out.println("4. Update Quantity");
            System.out.println("5. Delete Product");
            System.out.println("6. Back");
        } else {
            System.out.println("1. Add Product");
            System.out.println("2. View Products");
            System.out.println("3. Update Quantity");
            System.out.println("4. Delete Product");
            System.out.println("5. Back");
        }
    }

    // ---------------- LOAD PRODUCTS ----------------
    static void loadProducts(String table) {
        products.clear();
        String sql = "SELECT * FROM " + table;
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                products.add(new Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        table,
                        rs.getInt("quantity")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ---------------- ADD PRODUCT ----------------
    static void addProduct(String table) {
        System.out.print("ID: "); int id = sc.nextInt(); sc.nextLine();
        System.out.print("Name: "); String name = sc.nextLine();
        System.out.print("Quantity: "); int qty = sc.nextInt(); sc.nextLine();

        Product p = new Product(id, name, table, qty);
        products.add(p); // add to ArrayList

        // Save to DB
        String sql = "INSERT INTO " + table + " VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setInt(3, qty);
            ps.executeUpdate();
            System.out.println("✅ Product added successfully");
        } catch (Exception e) { e.printStackTrace(); }
    }

    // ---------------- VIEW PRODUCTS ----------------
    static void viewProducts() {
        if (products.isEmpty()) {
            System.out.println("Inventory empty!");
            return;
        }
        System.out.println("\nID | Name | Category | Qty");
        products.forEach(System.out::println);
    }

    // ---------------- VIEW SORTED RAW MATERIALS ----------------
    static void viewRawMaterialsSorted() {
        products.stream()
                .sorted(Comparator.comparingInt(Product::getQuantity))
                .forEach(System.out::println);
    }

    // ---------------- UPDATE PRODUCT QUANTITY ----------------
    static void updateProductQuantity(String table) {
        System.out.print("Enter Product ID: "); int id = sc.nextInt(); sc.nextLine();
        Product p = products.stream().filter(x -> x.getId() == id).findFirst().orElse(null);
        if (p != null) {
            System.out.print("Enter new Quantity: "); int qty = sc.nextInt(); sc.nextLine();
            p.setQuantity(qty); // update in memory

            String sql = "UPDATE " + table + " SET quantity = ? WHERE id = ?";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, qty);
                ps.setInt(2, id);
                ps.executeUpdate();
                System.out.println("✅ Quantity updated successfully");
            } catch (Exception e) { e.printStackTrace(); }
        } else {
            System.out.println("❌ Product not found");
        }
    }

    // ---------------- DELETE PRODUCT ----------------
    static void deleteProduct(String table) {
        System.out.print("Enter Product ID to delete: "); int id = sc.nextInt(); sc.nextLine();
        Product p = products.stream().filter(x -> x.getId() == id).findFirst().orElse(null);
        if (p != null) {
            products.remove(p); // remove from memory

            String sql = "DELETE FROM " + table + " WHERE id = ?";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, id);
                ps.executeUpdate();
                System.out.println("🗑️ Product deleted successfully");
            } catch (Exception e) { e.printStackTrace(); }
        } else {
            System.out.println("❌ Product not found");
        }
    }

    // ---------------- ALERTS ----------------
    static void checkLowStockRawMaterials() {
        products.stream()
                .filter(p -> p.getCategory().equals("raw_materials") && p.getQuantity() < 10)
                .forEach(p -> System.out.println("⚠️ LOW STOCK: " + p));
    }

    static void checkWIPDelayAlert() {
        products.stream()
                .filter(p -> p.getCategory().equals("wip_products") && p.getQuantity() > 100)
                .forEach(p -> System.out.println("⚠️ WIP DELAY: " + p));
    }

    static void checkFinishedGoodsOverstockAlert() {
        products.stream()
                .filter(p -> p.getCategory().equals("finished_goods") && p.getQuantity() > 200)
                .forEach(p -> System.out.println("⚠️ OVERSTOCK: " + p));
    }

    static void checkMROCriticalAlert() {
        products.stream()
                .filter(p -> p.getCategory().equals("mro_supplies") && p.getQuantity() < 5)
                .forEach(p -> System.out.println("🚨 CRITICAL MRO: " + p));
    }

    // ---------------- INVENTORY TYPE MENU ----------------
    static String selectInventoryTable() {
        System.out.println("\n-------------------Select Inventory Type--------------------");
        System.out.println("1. Raw Materials");
        System.out.println("2. Work in Progress");
        System.out.println("3. Finished Goods");
        System.out.println("4. MRO Supplies");
        System.out.println("5. Exit");
        System.out.print("Choose Type: ");

        int choice = sc.nextInt();
        sc.nextLine();

        return switch (choice) {
            case 1 -> "raw_materials";
            case 2 -> "wip_products";
            case 3 -> "finished_goods";
            case 4 -> "mro_supplies";
            case 5 -> null;
            default -> { System.out.println("Invalid choice"); yield null; }
        };
    }
}
