package com.restaurant.dao;

import com.restaurant.config.DBConnection;
import com.restaurant.exception.DatabaseOperationException;
import com.restaurant.model.Customer;
import com.restaurant.model.MenuItem;
import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import com.restaurant.model.enums.OrderStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * OrderDAO - Data Access Object for Customer Orders and Order Line Items.
 * 
 * Chitkara Syllabus Concepts Covered:
 * - JDBC: Complex joins, PreparedStatement
 * - Relational data mapping (Parent Order -> Child OrderItems)
 * - Handling NULL foreign keys (e.g. walk-in customer without ID)
 */
public class OrderDAO {
    private CustomerDAO customerDAO = new CustomerDAO();
    private MenuItemDAO menuItemDAO = new MenuItemDAO();

    /**
     * Creates an active order in the orders table.
     */
    public boolean createOrder(Order order) throws DatabaseOperationException {
        String sql = "INSERT INTO orders (table_number, customer_id, order_status) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, order.getTableNumber());
            if (order.getCustomer() != null && order.getCustomer().getCustomerId() > 0) {
                pstmt.setInt(2, order.getCustomer().getCustomerId());
            } else {
                pstmt.setNull(2, Types.INTEGER);
            }
            pstmt.setString(3, order.getStatus().name());

            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = pstmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        order.setOrderId(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to create order for table #" + order.getTableNumber(), e);
        }
    }

    /**
     * Inserts an item into order_items.
     */
    public boolean addOrderItem(int orderId, OrderItem item) throws DatabaseOperationException {
        String sql = "INSERT INTO order_items (order_id, item_id, quantity, unit_price) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, orderId);
            pstmt.setInt(2, item.getMenuItem().getItemId());
            pstmt.setInt(3, item.getQuantity());
            pstmt.setDouble(4, item.getUnitPrice());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to add item to order #" + orderId, e);
        }
    }

    /**
     * Removes an item from order_items by itemId.
     */
    public boolean removeOrderItem(int orderId, int itemId) throws DatabaseOperationException {
        String sql = "DELETE FROM order_items WHERE order_id = ? AND item_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, orderId);
            pstmt.setInt(2, itemId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to remove item " + itemId + " from order #" + orderId, e);
        }
    }

    /**
     * Retrieves the currently ACTIVE order for a table with its items.
     */
    public Order getActiveOrderByTable(int tableNumber) throws DatabaseOperationException {
        String sql = "SELECT order_id, table_number, customer_id, order_status, created_at " +
                     "FROM orders WHERE table_number = ? AND order_status = 'ACTIVE' ORDER BY order_id DESC LIMIT 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, tableNumber);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int orderId = rs.getInt("order_id");
                    int custId = rs.getInt("customer_id");
                    Customer customer = null;
                    if (!rs.wasNull() && custId > 0) {
                        customer = customerDAO.getCustomerById(custId);
                    }

                    Order order = new Order(
                            orderId,
                            tableNumber,
                            customer,
                            OrderStatus.valueOf(rs.getString("order_status")),
                            rs.getTimestamp("created_at")
                    );

                    // Load items for this order
                    order.setItems(getOrderItems(conn, orderId));
                    return order;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error fetching active order for table #" + tableNumber, e);
        }
        return null;
    }

    /**
     * Retrieves an order by its orderId.
     */
    public Order getOrderById(int orderId) throws DatabaseOperationException {
        String sql = "SELECT order_id, table_number, customer_id, order_status, created_at FROM orders WHERE order_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, orderId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int custId = rs.getInt("customer_id");
                    Customer customer = null;
                    if (!rs.wasNull() && custId > 0) {
                        customer = customerDAO.getCustomerById(custId);
                    }

                    Order order = new Order(
                            orderId,
                            rs.getInt("table_number"),
                            customer,
                            OrderStatus.valueOf(rs.getString("order_status")),
                            rs.getTimestamp("created_at")
                    );

                    order.setItems(getOrderItems(conn, orderId));
                    return order;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error fetching order #" + orderId, e);
        }
        return null;
    }

    /**
     * Helper to load line items for an order.
     */
    private List<OrderItem> getOrderItems(Connection conn, int orderId) throws SQLException {
        List<OrderItem> items = new ArrayList<>();
        String sql = "SELECT oi.item_id, oi.quantity, oi.unit_price, m.name, m.category, m.is_available " +
                     "FROM order_items oi JOIN menu_items m ON oi.item_id = m.item_id " +
                     "WHERE oi.order_id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    MenuItem mi = new MenuItem(
                            rs.getInt("item_id"),
                            rs.getString("name"),
                            rs.getString("category"),
                            rs.getDouble("unit_price"),
                            rs.getBoolean("is_available")
                    );
                    items.add(new OrderItem(mi, rs.getInt("quantity"), rs.getDouble("unit_price")));
                }
            }
        }
        return items;
    }
}
