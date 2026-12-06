package com.restaurant.discount;

/**
 * FestivalDiscount - Seasonal festive promotion with tiered percentage.
 * 
 * Chitkara Syllabus: Inheritance and Polymorphism
 */
public class FestivalDiscount extends Discount {
    private String festivalName;
    private double festivePercentage;

    public FestivalDiscount(String festivalName, double festivePercentage) {
        super("FESTIVE_" + festivalName.toUpperCase(), 
              String.format("%s Festive Special: %.1f%% off", festivalName, festivePercentage));
        this.festivalName = festivalName;
        this.festivePercentage = festivePercentage;
    }

    @Override
    public double calculateDiscount(double subtotal) {
        if (subtotal < 500) {
            // Festival discount applies only for family/festive orders >= 500
            return 0.0;
        }
        return subtotal * (festivePercentage / 100.0);
    }

    public String getFestivalName() { return festivalName; }
    public double getFestivePercentage() { return festivePercentage; }
}
