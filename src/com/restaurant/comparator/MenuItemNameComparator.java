package com.restaurant.comparator;

import com.restaurant.model.MenuItem;
import java.util.Comparator;

/**
 * MenuItemNameComparator - Custom sorting for menu items alphabetically by name.
 * 
 * Chitkara Syllabus: Comparator Interface
 */
public class MenuItemNameComparator implements Comparator<MenuItem> {
    @Override
    public int compare(MenuItem item1, MenuItem item2) {
        if (item1 == null && item2 == null) return 0;
        if (item1 == null) return -1;
        if (item2 == null) return 1;

        return item1.getName().compareToIgnoreCase(item2.getName());
    }
}
