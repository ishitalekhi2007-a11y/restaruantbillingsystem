package com.restaurant.exception;

/**
 * MenuItemNotFoundException - Thrown when a customer orders an item ID that doesn't exist.
 */
public class MenuItemNotFoundException extends RestaurantException {
    public MenuItemNotFoundException(int itemId) {
        super("Menu Item with ID " + itemId + " was not found or is currently unavailable!");
    }
}
