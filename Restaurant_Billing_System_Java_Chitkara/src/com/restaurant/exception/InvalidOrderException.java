package com.restaurant.exception;

/**
 * InvalidOrderException - Thrown when attempting an illegal order operation
 * (e.g., billing an empty order, removing non-existent item).
 */
public class InvalidOrderException extends RestaurantException {
    public InvalidOrderException(String message) {
        super(message);
    }
}
