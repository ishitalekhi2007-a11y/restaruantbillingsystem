package com.restaurant.exception;

/**
 * DatabaseOperationException - Thrown when a JDBC transaction, query, or connection fails.
 */
public class DatabaseOperationException extends RestaurantException {
    public DatabaseOperationException(String message, Throwable cause) {
        super(message, cause);
    }
}
