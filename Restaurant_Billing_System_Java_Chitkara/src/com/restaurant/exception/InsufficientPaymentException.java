package com.restaurant.exception;

/**
 * InsufficientPaymentException - Thrown when payment amount tendered is less than bill total.
 */
public class InsufficientPaymentException extends RestaurantException {
    private double requiredAmount;
    private double paidAmount;

    public InsufficientPaymentException(double requiredAmount, double paidAmount) {
        super(String.format("Payment failed: Required Rs. %.2f, but received Rs. %.2f (Short by Rs. %.2f)",
                requiredAmount, paidAmount, (requiredAmount - paidAmount)));
        this.requiredAmount = requiredAmount;
        this.paidAmount = paidAmount;
    }

    public double getRequiredAmount() { return requiredAmount; }
    public double getPaidAmount() { return paidAmount; }
}
