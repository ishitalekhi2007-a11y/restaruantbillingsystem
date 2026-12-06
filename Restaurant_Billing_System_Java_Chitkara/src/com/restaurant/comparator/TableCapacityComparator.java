package com.restaurant.comparator;

import com.restaurant.model.Table;
import java.util.Comparator;

/**
 * TableCapacityComparator - Sorts restaurant tables by seating capacity.
 * 
 * Chitkara Syllabus: Comparator Interface
 */
public class TableCapacityComparator implements Comparator<Table> {
    @Override
    public int compare(Table t1, Table t2) {
        if (t1 == null && t2 == null) return 0;
        if (t1 == null) return -1;
        if (t2 == null) return 1;

        // Primary: capacity asc; Secondary: table number asc
        int capCompare = Integer.compare(t1.getCapacity(), t2.getCapacity());
        if (capCompare != 0) {
            return capCompare;
        }
        return Integer.compare(t1.getTableNumber(), t2.getTableNumber());
    }
}
