package com.restaurant.model;

/**
 * Billable Interface - Contract for all billing entities in the restaurant system.
 * 
 * Chitkara Syllabus Concepts Covered:
 * - OOP: Abstraction and Interfaces
 * - Method contracts (default constants and abstract methods)
 */
public interface Billable {
    // Constant for standard Restaurant GST in India (5% = 2.5% CGST + 2.5% SGST)
    double DEFAULT_GST_RATE = 5.0;

    double calculateSubtotal();
    double calculateDiscountAmount();
    double calculateTaxAmount();
    double calculateFinalAmount();
    String generateReceipt();
    void printReceipt();
}
