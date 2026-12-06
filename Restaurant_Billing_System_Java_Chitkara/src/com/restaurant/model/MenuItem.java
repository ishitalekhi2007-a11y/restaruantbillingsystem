package com.restaurant.model;

/**
 * MenuItem - Represents a food or beverage item on the restaurant menu.
 * 
 * Chitkara Syllabus Concepts Covered:
 * - OOP: Classes, objects, data encapsulation
 * - Constructor chaining using 'this(...)'
 * - Comparable Interface: Natural ordering of menu items by itemId
 * - String formatting (String.format)
 */
public class MenuItem implements Comparable<MenuItem> {
    private int itemId;
    private String name;
    private String category;
    private double price;
    private boolean isAvailable;

    // Default Constructor chaining
    public MenuItem() {
        this(0, "Unnamed Item", "General", 0.0, true);
    }

    // Overloaded Constructor without ID (for newly created items before DB insertion)
    public MenuItem(String name, String category, double price) {
        this(0, name, category, price, true);
    }

    // Full Parameterized Constructor
    public MenuItem(int itemId, String name, String category, double price, boolean isAvailable) {
        this.itemId = itemId;
        this.name = (name != null) ? name.trim() : "";
        this.category = (category != null) ? category.trim() : "General";
        this.price = (price >= 0) ? price : 0.0;
        this.isAvailable = isAvailable;
    }

    // Comparable Interface Implementation: Natural Ordering by Item ID
    @Override
    public int compareTo(MenuItem other) {
        if (other == null) return 1;
        return Integer.compare(this.itemId, other.itemId);
    }

    // Getters and Setters
    public int getItemId() { return this.itemId; }
    public void setItemId(int itemId) { this.itemId = itemId; }

    public String getName() { return this.name; }
    public void setName(String name) { this.name = (name != null) ? name.trim() : ""; }

    public String getCategory() { return this.category; }
    public void setCategory(String category) { this.category = (category != null) ? category.trim() : ""; }

    public double getPrice() { return this.price; }
    public void setPrice(double price) { this.price = (price >= 0) ? price : 0.0; }

    public boolean isAvailable() { return this.isAvailable; }
    public void setAvailable(boolean available) { this.isAvailable = available; }

    @Override
    public String toString() {
        return String.format("[ID: %-3d] %-25s | %-12s | Rs. %8.2f | %s",
                itemId, name, category, price, (isAvailable ? "Available" : "Out of Stock"));
    }
}
