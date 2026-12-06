package com.restaurant.discount;

/**
 * Discount - Abstract base class representing a discount strategy.
 * 
 * Chitkara Syllabus Concepts Covered:
 * - OOP: Abstraction (abstract class and abstract method)
 * - Polymorphism: dynamic method dispatch based on discount type
 * - Encapsulation (protected fields and public template methods)
 */
public abstract class Discount {
    protected String discountCode;
    protected String description;

    public Discount(String discountCode, String description) {
        this.discountCode = (discountCode != null) ? discountCode.trim().toUpperCase() : "GENERAL";
        this.description = description;
    }

    /**
     * Abstract method: Subclasses must provide their own specific discount calculation.
     * 
     * @param subtotal the bill subtotal before tax
     * @return discount amount in rupees
     */
    public abstract double calculateDiscount(double subtotal);

    public String getDiscountCode() {
        return discountCode;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s", discountCode, description);
    }
}
