package com.restaurant.exception;

/**
 * TableNotFoundException - Thrown when a table number is invalid or not registered.
 */
public class TableNotFoundException extends RestaurantException {
    public TableNotFoundException(int tableNumber) {
        super("Table #" + tableNumber + " does not exist in the restaurant registry!");
    }
}
