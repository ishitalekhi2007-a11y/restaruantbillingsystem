package com.restaurant.discount;

import com.restaurant.model.Customer;
import com.restaurant.model.VIPCustomer;

/**
 * MembershipDiscount - Exclusive discount strategy for VIP loyalty members.
 * 
 * Chitkara Syllabus:
 * - Polymorphism & Dynamic Type Checking (instanceof)
 * - Discount strategy inheritance
 */
public class MembershipDiscount extends Discount {
    private Customer customer;

    public MembershipDiscount(Customer customer) {
        super("MEMBERSHIP_VIP", "Exclusive VIP Club 15% discount for premium guests");
        this.customer = customer;
    }

    @Override
    public double calculateDiscount(double subtotal) {
        // Only valid for VIP Customer instances
        if (customer instanceof VIPCustomer && subtotal > 0) {
            return subtotal * 0.15; // 15% VIP discount
        }
        return 0.0;
    }

    public Customer getCustomer() { return customer; }
}
