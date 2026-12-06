package com.restaurant.discount;

/**
 * PercentageDiscount - Applies a percentage discount with an optional maximum cap.
 * 
 * Chitkara Syllabus: Inheritance and Polymorphism
 */
public class PercentageDiscount extends Discount {
    private double percentage;
    private double maxDiscountCap;

    public PercentageDiscount(String code, double percentage, double maxDiscountCap) {
        super(code, String.format("%.1f%% off up to Rs. %.2f", percentage, maxDiscountCap));
        this.percentage = percentage;
        this.maxDiscountCap = maxDiscountCap;
    }

    @Override
    public double calculateDiscount(double subtotal) {
        if (subtotal <= 0) return 0.0;
        double rawDiscount = subtotal * (percentage / 100.0);
        return Math.min(rawDiscount, maxDiscountCap);
    }

    public double getPercentage() { return percentage; }
    public double getMaxDiscountCap() { return maxDiscountCap; }
}
