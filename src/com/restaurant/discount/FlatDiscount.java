package com.restaurant.discount;

/**
 * FlatDiscount - Deducts a fixed rupee amount when minimum order threshold is met.
 * 
 * Chitkara Syllabus: Inheritance and Polymorphism
 */
public class FlatDiscount extends Discount {
    private double flatAmount;
    private double minOrderValue;

    public FlatDiscount(String code, double flatAmount, double minOrderValue) {
        super(code, String.format("Flat Rs. %.2f off on minimum order of Rs. %.2f", flatAmount, minOrderValue));
        this.flatAmount = flatAmount;
        this.minOrderValue = minOrderValue;
    }

    @Override
    public double calculateDiscount(double subtotal) {
        if (subtotal >= minOrderValue) {
            // Cannot discount more than subtotal
            return Math.min(flatAmount, subtotal);
        }
        return 0.0;
    }

    public double getFlatAmount() { return flatAmount; }
    public double getMinOrderValue() { return minOrderValue; }
}
