package com.restaurant.comparator;

import com.restaurant.model.MenuItem;
import java.util.Comparator;

/**
 * MenuItemPriceComparator - Custom sorting for menu items by price.
 * 
 * Chitkara Syllabus Concepts Covered:
 * - Collections: Comparator Interface vs Comparable Interface
 * - Custom sorting logic (Ascending or Descending order)
 */
public class MenuItemPriceComparator implements Comparator<MenuItem> {
    private boolean ascending;

    public MenuItemPriceComparator() {
        this(true); // default to ascending
    }

    public MenuItemPriceComparator(boolean ascending) {
        this.ascending = ascending;
    }

    @Override
    public int compare(MenuItem item1, MenuItem item2) {
        if (item1 == null && item2 == null) return 0;
        if (item1 == null) return -1;
        if (item2 == null) return 1;

        int result = Double.compare(item1.getPrice(), item2.getPrice());
        return ascending ? result : -result;
    }
}
