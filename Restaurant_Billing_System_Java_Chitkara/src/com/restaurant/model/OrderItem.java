package com.restaurant.model;

/**
 * OrderItem - Represents an individual line item in a customer's order.
 * 
 * Chitkara Syllabus:
 * - OOP composition
 * - Constructors and calculations
 */
public class OrderItem {
    private MenuItem menuItem;
    private int quantity;
    private double unitPrice;

    public OrderItem(MenuItem menuItem, int quantity) {
        this.menuItem = menuItem;
        this.quantity = Math.max(1, quantity);
        this.unitPrice = (menuItem != null) ? menuItem.getPrice() : 0.0;
    }

    public OrderItem(MenuItem menuItem, int quantity, double unitPrice) {
        this.menuItem = menuItem;
        this.quantity = Math.max(1, quantity);
        this.unitPrice = unitPrice;
    }

    public double getSubtotal() {
        return this.quantity * this.unitPrice;
    }

    public MenuItem getMenuItem() { return menuItem; }
    public void setMenuItem(MenuItem menuItem) { this.menuItem = menuItem; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = Math.max(1, quantity); }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    @Override
    public String toString() {
        String itemName = (menuItem != null) ? menuItem.getName() : "Item";
        return String.format("%-22s x %2d @ Rs. %7.2f = Rs. %8.2f",
                itemName, quantity, unitPrice, getSubtotal());
    }
}
