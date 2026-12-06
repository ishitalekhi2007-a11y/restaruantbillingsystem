package com.restaurant.model;

/**
 * VIPCustomer - Represents a premium loyalty club member.
 * 
 * Chitkara Syllabus:
 * - Inheritance (subclass with specialized perks)
 * - Polymorphism (higher reward multiplier)
 * - super keyword
 */
public class VIPCustomer extends Customer {

    public VIPCustomer(String name, String phone) {
        super(name, phone, 100); // VIPs start with 100 bonus welcome points
    }

    public VIPCustomer(int customerId, String name, String phone, int loyaltyPoints) {
        super(customerId, name, phone, loyaltyPoints);
    }

    @Override
    public String getCustomerType() {
        return "VIP";
    }

    /**
     * VIP members earn 2 loyalty points for every Rs. 100 spent (double rewards).
     */
    @Override
    public int calculateEarnedPoints(double billAmount) {
        if (billAmount <= 0) return 0;
        return (int) ((billAmount / 100.0) * 2);
    }
}
