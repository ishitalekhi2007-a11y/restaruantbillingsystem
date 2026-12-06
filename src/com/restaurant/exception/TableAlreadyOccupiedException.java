package com.restaurant.exception;

/**
 * TableAlreadyOccupiedException - Thrown when attempting to assign a table
 * that is currently occupied or reserved.
 * 
 * Chitkara Syllabus: Custom Exception handling
 */
public class TableAlreadyOccupiedException extends RestaurantException {
    private int tableNumber;

    public TableAlreadyOccupiedException(int tableNumber) {
        super("Table #" + tableNumber + " is already OCCUPIED and cannot be assigned!");
        this.tableNumber = tableNumber;
    }

    public int getTableNumber() {
        return tableNumber;
    }
}
