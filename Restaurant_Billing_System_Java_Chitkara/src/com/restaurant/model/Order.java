package com.restaurant.model;

import com.restaurant.model.enums.OrderStatus;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

/**
 * Order - Represents a customer order for a specific table.
 * 
 * Chitkara Syllabus Concepts Covered:
 * - Collections: ArrayList for items
 * - Iterators: Iterator and ListIterator for forward and reverse traversal and safe removal
 * - Strings: StringBuilder for structured bill and summary output
 * - static fields (orderCounter)
 * - Constructor chaining
 */
public class Order {
    private static int orderCounter = 500;

    private int orderId;
    private int tableNumber;
    private Customer customer;
    private List<OrderItem> items;
    private OrderStatus status;
    private Date createdAt;

    // Default Constructor chaining
    public Order() {
        this(0, null);
    }

    // Overloaded Constructor for a table and customer
    public Order(int tableNumber, Customer customer) {
        this(++orderCounter, tableNumber, customer, OrderStatus.ACTIVE, new Date());
    }

    // Full Parameterized Constructor
    public Order(int orderId, int tableNumber, Customer customer, OrderStatus status, Date createdAt) {
        this.orderId = orderId;
        this.tableNumber = tableNumber;
        this.customer = customer;
        this.status = (status != null) ? status : OrderStatus.ACTIVE;
        this.createdAt = (createdAt != null) ? createdAt : new Date();
        this.items = new ArrayList<>(); // ArrayList from Java Collections
    }

    /**
     * Adds an item to the order. If the item already exists, quantity is incremented.
     */
    public void addItem(MenuItem menuItem, int quantity) {
        if (menuItem == null || quantity <= 0) return;

        // Check if item already exists in the order
        for (OrderItem orderItem : items) {
            if (orderItem.getMenuItem().getItemId() == menuItem.getItemId()) {
                orderItem.setQuantity(orderItem.getQuantity() + quantity);
                return;
            }
        }
        // If not found, add a new OrderItem to the ArrayList
        items.add(new OrderItem(menuItem, quantity));
    }

    /**
     * Demonstrates Iterator<OrderItem>: Safely removes an item by its Item ID
     * without causing ConcurrentModificationException.
     * 
     * @param itemId the ID of the menu item to remove
     * @return true if item was found and removed, false otherwise
     */
    public boolean removeItemById(int itemId) {
        Iterator<OrderItem> iterator = items.iterator();
        while (iterator.hasNext()) {
            OrderItem orderItem = iterator.next();
            if (orderItem.getMenuItem().getItemId() == itemId) {
                iterator.remove(); // Safe removal via Iterator
                return true;
            }
        }
        return false;
    }

    /**
     * Demonstrates ListIterator<OrderItem>: Traverses backwards to review recent items
     * or adjust quantities.
     */
    public String getItemsInReverseOrder() {
        StringBuilder sb = new StringBuilder("=== Order Items in Reverse (Recent First) ===\n");
        ListIterator<OrderItem> listIterator = items.listIterator(items.size());
        while (listIterator.hasPrevious()) {
            OrderItem item = listIterator.previous();
            sb.append(" <- ").append(item.toString()).append("\n");
        }
        return sb.toString();
    }

    /**
     * Calculates the subtotal amount for all items in the order.
     */
    public double calculateSubtotal() {
        double subtotal = 0.0;
        for (OrderItem item : items) {
            subtotal += item.getSubtotal();
        }
        return subtotal;
    }

    public int getTotalItemCount() {
        int count = 0;
        for (OrderItem item : items) {
            count += item.getQuantity();
        }
        return count;
    }

    // Getters and Setters
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public int getTableNumber() { return tableNumber; }
    public void setTableNumber(int tableNumber) { this.tableNumber = tableNumber; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        String custName = (customer != null) ? customer.getName() : "Guest";
        return String.format("Order #%-4d | Table #%-2d | Customer: %-15s | Items: %-2d | Status: %s",
                orderId, tableNumber, custName, items.size(), status);
    }
}
