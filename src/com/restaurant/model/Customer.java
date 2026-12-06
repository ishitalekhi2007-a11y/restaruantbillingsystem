package com.restaurant.model;

/**
 * Customer - Base class representing a restaurant patron.
 * 
 * Chitkara Syllabus Concepts Covered:
 * - OOP: Inheritance base class
 * - Polymorphism: dynamic method dispatch
 * - static fields (ID generation counter)
 * - Encapsulation (protected and private members)
 */
public abstract class Customer {
    private static int customerIdCounter = 1000;

    protected int customerId;
    protected String name;
    protected String phone;
    protected int loyaltyPoints;

    // Default Constructor chaining
    public Customer() {
        this("Walk-in Guest", "0000000000", 0);
    }

    // Parameterized Constructor
    public Customer(String name, String phone, int loyaltyPoints) {
        this(++customerIdCounter, name, phone, loyaltyPoints);
    }

    // Full Constructor
    public Customer(int customerId, String name, String phone, int loyaltyPoints) {
        this.customerId = customerId;
        this.name = (name != null) ? name.trim() : "Guest";
        this.phone = (phone != null) ? phone.trim() : "";
        this.loyaltyPoints = Math.max(0, loyaltyPoints);
    }

    // Abstract method: Enforces polymorphic behavior in subclasses
    public abstract String getCustomerType();

    // Polymorphic method to calculate loyalty points gained from a bill amount
    public abstract int calculateEarnedPoints(double billAmount);

    // Common method to add points
    public void addLoyaltyPoints(int points) {
        if (points > 0) {
            this.loyaltyPoints += points;
        }
    }

    // Getters and Setters
    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public int getLoyaltyPoints() { return loyaltyPoints; }
    public void setLoyaltyPoints(int points) { this.loyaltyPoints = Math.max(0, points); }

    @Override
    public String toString() {
        return String.format("[%s] #%-4d %-20s | Phone: %-10s | Points: %d",
                getCustomerType(), customerId, name, phone, loyaltyPoints);
    }
}
