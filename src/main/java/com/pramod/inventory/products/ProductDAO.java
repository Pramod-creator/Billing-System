package com.pramod.inventory.products;

import com.pramod.inventory.db.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    public ProductDAO() {
        createTable();
        ensureCategoryColumnExists();
    }

    public void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS products ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL, "
                + "price REAL NOT NULL, "
                + "quantity INTEGER NOT NULL"
                + ")"; // category may be added later
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement()) {
            st.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void ensureCategoryColumnExists() {
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("PRAGMA table_info(products)")) {

            boolean hasCategory = false;
            while (rs.next()) {
                String colName = rs.getString("name");
                if ("category".equalsIgnoreCase(colName)) {
                    hasCategory = true;
                    break;
                }
            }
            if (!hasCategory) {
                st.execute("ALTER TABLE products ADD COLUMN category TEXT");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // --- Methods expected by ProductsFrame ---

    // Used in ProductsFrame.addProduct()
    public void addProduct(Product p) {
        insertProduct(p); // reuse existing method
    }

    // Used in ProductsFrame.editProduct()
    public void editProduct(Product p) {
        updateProduct(p); // reuse existing method
    }

    // Used in ProductsFrame.deleteProduct()
    public void deleteProductById(int id) {
        deleteProduct(id); // reuse existing method
    }

    // Used in ProductsFrame.getProductById()
    public Product getProductById(int id) {
        String sql = "SELECT id, name, price, quantity, category FROM products WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Product(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getDouble("price"),
                            rs.getInt("quantity"),
                            rs.getString("category")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // --- Existing methods ---

    public void insertProduct(Product p) {
        String sql = "INSERT INTO products(name, price, quantity, category) VALUES(?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setDouble(2, p.getPrice());
            ps.setInt(3, p.getQuantity());
            ps.setString(4, p.getCategory());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateProduct(Product p) {
        String sql = "UPDATE products SET name=?, price=?, quantity=?, category=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setDouble(2, p.getPrice());
            ps.setInt(3, p.getQuantity());
            ps.setString(4, p.getCategory());
            ps.setInt(5, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteProduct(int id) {
        String sql = "DELETE FROM products WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Product> getAllProducts() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT id, name, price, quantity, category FROM products";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Product p = new Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getInt("quantity"),
                        rs.getString("category")
                );
                list.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
