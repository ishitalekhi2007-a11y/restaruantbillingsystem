package com.restaurant.dao;

import com.restaurant.config.DBConnection;
import com.restaurant.exception.DatabaseOperationException;
import com.restaurant.model.MenuItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * MenuItemDAO - Data Access Object for Menu Items.
 * 
 * Chitkara Syllabus Concepts Covered:
 * - JDBC: PreparedStatement parameterized queries (SQL injection prevention)
 * - executeQuery() and executeUpdate()
 * - Full CRUD on restaurant menu items
 * - Handling ResultSet types (getInt, getString, getDouble, getBoolean)
 */
public class MenuItemDAO {

    /**
     * CREATE: Inserts a new menu item.
     */
    public boolean addMenuItem(MenuItem item) throws DatabaseOperationException {
        String sql = "INSERT INTO menu_items (name, category, price, is_available) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, item.getName());
            pstmt.setString(2, item.getCategory());
            pstmt.setDouble(3, item.getPrice());
            pstmt.setBoolean(4, item.isAvailable());

            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = pstmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        item.setItemId(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to insert menu item: " + item.getName(), e);
        }
    }

    /**
     * READ: Retrieves all menu items.
     */
    public List<MenuItem> getAllMenuItems() throws DatabaseOperationException {
        List<MenuItem> items = new ArrayList<>();
        String sql = "SELECT item_id, name, category, price, is_available FROM menu_items ORDER BY category, name";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                items.add(new MenuItem(
                        rs.getInt("item_id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getDouble("price"),
                        rs.getBoolean("is_available")
                ));
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to query menu items from database", e);
        }
        return items;
    }

    /**
     * READ: Fetches a single menu item by its ID.
     */
    public MenuItem getMenuItemById(int itemId) throws DatabaseOperationException {
        String sql = "SELECT item_id, name, category, price, is_available FROM menu_items WHERE item_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, itemId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new MenuItem(
                            rs.getInt("item_id"),
                            rs.getString("name"),
                            rs.getString("category"),
                            rs.getDouble("price"),
                            rs.getBoolean("is_available")
                    );
                }
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error fetching menu item ID: " + itemId, e);
        }
        return null;
    }

    /**
     * UPDATE: Updates price and availability of a menu item.
     */
    public boolean updateMenuItem(int itemId, double newPrice, boolean isAvailable) throws DatabaseOperationException {
        String sql = "UPDATE menu_items SET price = ?, is_available = ? WHERE item_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDouble(1, newPrice);
            pstmt.setBoolean(2, isAvailable);
            pstmt.setInt(3, itemId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to update menu item ID: " + itemId, e);
        }
    }

    /**
     * DELETE: Deletes a menu item from the catalog.
     */
    public boolean deleteMenuItem(int itemId) throws DatabaseOperationException {
        String sql = "DELETE FROM menu_items WHERE item_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, itemId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to delete menu item ID: " + itemId, e);
        }
    }
}
