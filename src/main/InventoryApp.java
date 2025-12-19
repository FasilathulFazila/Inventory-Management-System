package main;

import java.sql.*;
import java.util.Scanner;

public class InventoryApp {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        while (true) {
        	String tableName = selectInventoryTable();
        	if (tableName == null) {
        	    System.out.println("Exiting Inventory System...");
        	    return;
        	}

        	switch (tableName) {
        	    case "raw_materials" -> checkLowStockRawMaterials();
        	    case "wip_products" -> checkWIPDelayAlert();
        	    case "finished_goods" -> checkFinishedGoodsOverstockAlert();
        	    case "mro_supplies" -> checkMROCriticalAlert();
        	}


            while (true) {

                // Special menu for RAW MATERIALS
                if (tableName.equals("raw_materials")) {
                	System.out.println("\n----------Please choose an operation to manage-----------");
                    System.out.println("\n1. Add Product");
                    System.out.println("2. View Products");
                    System.out.println("3. View Products (Low → High Stock)");
                    System.out.println("4. Update Quantity");
                    System.out.println("5. Delete Product");
                    System.out.println("6. Back");
                } else {
                	System.out.println("\n----------Please choose an operation to manage-----------");
                    System.out.println("\n1. Add Product");
                    System.out.println("2. View Products");
                    System.out.println("3. Update Quantity");
                    System.out.println("4. Delete Product");
                    System.out.println("5. Back");
                }

                System.out.print("Choose option: ");
                int choice = sc.nextInt();

                if (tableName.equals("raw_materials")) {

                    switch (choice) {
                    case 1 -> addProduct(tableName);
                    case 2 -> viewProducts(tableName);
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
                    case 2 -> viewProducts(tableName);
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

    // ---------------- INVENTORY TYPE MENU ----------------

    static String selectInventoryTable() {
        System.out.println("\n-------------------Select Inventory Type--------------------");
        System.out.println("\n1. Raw Materials");
        System.out.println("2. Work in Progress");
        System.out.println("3. Finished Goods");
        System.out.println("4. MRO Supplies");
        System.out.println("5. Exit");
        System.out.print("Choose Type: ");

        int choice = sc.nextInt();

        return switch (choice) {
            case 1 -> "raw_materials";
            case 2 -> "wip_products";
            case 3 -> "finished_goods";
            case 4 -> "mro_supplies";
            case 5 -> null;
            default -> {
                System.out.println("Invalid choice");
                yield null;
            }
        };
    }

    // ---------------- ADD PRODUCT ----------------

    static void addProduct(String table) {

        System.out.print("ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("Name: ");
        String name = sc.nextLine();

        System.out.print("Quantity: ");
        int qty = sc.nextInt();

  

        String sql = "INSERT INTO " + table + " VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setInt(3, qty);
     

            ps.executeUpdate();
            System.out.println("✅ Product added successfully");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ---------------- VIEW PRODUCTS ----------------

    static void viewProducts(String table) {

        String sql = "SELECT * FROM " + table;

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\nID | Name | Quantity");

            while (rs.next()) {
                System.out.println(
                        rs.getInt("id") + " | " +
                        rs.getString("name") + " | " +
                        rs.getInt("quantity") 
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // ---------------- UPDATE PRODUCT QUANTITY ----------------
    static void updateProductQuantity(String table) {

        System.out.print("Enter Product ID: ");
        int id = sc.nextInt();
        sc.nextLine(); // consume newline

        System.out.print("Enter new Quantity: ");
        int qty = sc.nextInt();
        sc.nextLine(); // consume newline

        String sql = "UPDATE " + table + " SET quantity = ? WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, qty);
            ps.setInt(2, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("✅ Quantity updated successfully");
            } else {
                System.out.println("❌ Product not found");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    
    
    
    // ---------------- DELETE PRODUCTS ----------------
    static void deleteProduct(String table) {

        System.out.print("Enter Product ID to delete: ");
        int id = sc.nextInt();
        sc.nextLine(); // consume newline

        String sql = "DELETE FROM " + table + " WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("🗑️ Product deleted successfully");
            } else {
                System.out.println("❌ Product not found");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    // -------- RAW MATERIALS SORTED BY QUANTITY --------

    static void viewRawMaterialsSorted() {

        String sql = "SELECT * FROM raw_materials ORDER BY quantity ASC";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            System.out.println("\nID | Name | Quantity (Low → High)");

            while (rs.next()) {
                System.out.println(
                        rs.getInt("id") + " | " +
                        rs.getString("name") + " | " +
                        rs.getInt("quantity") 
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // -------- RAW MATERIALS LOW STOCK ALERT --------
    
    static void checkLowStockRawMaterials() {

        String sql = "SELECT name, quantity FROM raw_materials WHERE quantity < 10";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            boolean hasLowStock = false;

            while (rs.next()) {
                if (!hasLowStock) {
                    System.out.println("\n⚠️ LOW STOCK ALERT in RAW MATERIALS");
                    hasLowStock = true;
                }

                System.out.println(
                    rs.getString("name") +
                    " → Qty: " + rs.getInt("quantity")
                );
            }

            if (hasLowStock) {
                System.out.println("Please restock soon!");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // -------- WIN - PRODUCTION DELAY ALERT --------
    
    static void checkWIPDelayAlert() {

        String sql = "SELECT name, quantity FROM wip_products WHERE quantity > 100";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            boolean alertShown = false;

            while (rs.next()) {
                if (!alertShown) {
                    System.out.println("\n⚠️ WIP DELAY ALERT!");
                    alertShown = true;
                }
                System.out.println(
                    "⚠️ " + rs.getString("name") +
                    " → Qty: " + rs.getInt("quantity")
                );
            }

            if (alertShown) {
                System.out.println("⚠️ Possible production bottleneck detected.\n");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // -------- FINISHED GOODS – OVERSTOCK ALERT --------
    
    static void checkFinishedGoodsOverstockAlert() {

        String sql = "SELECT name, quantity FROM finished_goods WHERE quantity > 200";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            boolean alertShown = false;

            while (rs.next()) {
                if (!alertShown) {
                    System.out.println("\n⚠️ FINISHED GOODS OVERSTOCK ALERT!");
                    alertShown = true;
                }
                System.out.println(
                    "⚠️ " + rs.getString("name") +
                    " → Qty: " + rs.getInt("quantity")
                );
            }

            if (alertShown) {
                System.out.println("⚠️ Consider promotions or stock clearance.\n");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // -------- MRO – CRITICAL STOCK ALERT --------
    
    static void checkMROCriticalAlert() {

        String sql = "SELECT name, quantity FROM mro_supplies WHERE quantity < 5";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            boolean alertShown = false;

            while (rs.next()) {
                if (!alertShown) {
                    System.out.println("\n🚨 CRITICAL MRO ALERT!");
                    alertShown = true;
                }
                System.out.println(
                    "🚨 " + rs.getString("name") +
                    " → Qty: " + rs.getInt("quantity")
                );
            }

            if (alertShown) {
                System.out.println("🚨 Immediate maintenance restocking required!\n");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }




}
