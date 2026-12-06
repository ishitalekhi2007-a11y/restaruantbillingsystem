package com.restaurant.dao;

import com.restaurant.config.DBConnection;
import com.restaurant.exception.DatabaseOperationException;
import com.restaurant.model.Customer;
import com.restaurant.model.RegularCustomer;
import com.restaurant.model.VIPCustomer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * CustomerDAO - Data Access Object for Customers.
 * 
 * Chitkara Syllabus Concepts Covered:
 * - JDBC: PreparedStatement and executeQuery / executeUpdate
 * - Polymorphic mapping: instantiates RegularCustomer or VIPCustomer dynamically
 */
public class CustomerDAO {

    public boolean addCustomer(Customer customer) throws DatabaseOperationException {
        String sql = "INSERT INTO customers (name, phone, customer_type, loyalty_points) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, customer.getName());
            pstmt.setString(2, customer.getPhone());
            pstmt.setString(3, customer.getCustomerType());
            pstmt.setInt(4, customer.getLoyaltyPoints());

            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = pstmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        customer.setCustomerId(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to register customer: " + customer.getName(), e);
        }
    }

    public Customer getCustomerById(int customerId) throws DatabaseOperationException {
        String sql = "SELECT customer_id, name, phone, customer_type, loyalty_points FROM customers WHERE customer_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToCustomer(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error fetching customer ID: " + customerId, e);
        }
        return null;
    }

    public Customer getCustomerByPhone(String phone) throws DatabaseOperationException {
        String sql = "SELECT customer_id, name, phone, customer_type, loyalty_points FROM customers WHERE phone = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, phone != null ? phone.trim() : "");
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToCustomer(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error fetching customer by phone: " + phone, e);
        }
        return null;
    }

    public List<Customer> getAllCustomers() throws DatabaseOperationException {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT customer_id, name, phone, customer_type, loyalty_points FROM customers ORDER BY name";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapRowToCustomer(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to list customers", e);
        }
        return list;
    }

    public boolean updateLoyaltyPoints(int customerId, int points) throws DatabaseOperationException {
        String sql = "UPDATE customers SET loyalty_points = ? WHERE customer_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, points);
            pstmt.setInt(2, customerId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to update points for customer ID: " + customerId, e);
        }
    }

    /**
     * Polymorphic Factory Method: Instantiates RegularCustomer or VIPCustomer
     * based on the customer_type column.
     */
    private Customer mapRowToCustomer(ResultSet rs) throws SQLException {
        int id = rs.getInt("customer_id");
        String name = rs.getString("name");
        String phone = rs.getString("phone");
        String type = rs.getString("customer_type");
        int points = rs.getInt("loyalty_points");

        if ("VIP".equalsIgnoreCase(type)) {
            return new VIPCustomer(id, name, phone, points);
        } else {
            return new RegularCustomer(id, name, phone, points);
        }
    }
}
