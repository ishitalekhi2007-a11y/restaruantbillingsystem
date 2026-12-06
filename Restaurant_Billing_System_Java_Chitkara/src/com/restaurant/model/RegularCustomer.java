package com.restaurant.model;

/**
 * RegularCustomer - Represents a standard dining customer.
 * 
 * Chitkara Syllabus:
 * - Inheritance (extends Customer)
 * - super() keyword to invoke parent constructor
 * - Method Overriding (@Override)
 */
public class RegularCustomer extends Customer {

    public RegularCustomer(String name, String phone) {
        super(name, phone, 0);
    }

    public RegularCustomer(int customerId, String name, String phone, int loyaltyPoints) {
        super(customerId, name, phone, loyaltyPoints);
    }

    @Override
    public String getCustomerType() {
        return "REGULAR";
    }

    /**
     * Regular customers earn 1 loyalty point for every Rs. 100 spent.
     */
    @Override
    public int calculateEarnedPoints(double billAmount) {
        if (billAmount <= 0) return 0;
        return (int) (billAmount / 100.0);
    }
}
