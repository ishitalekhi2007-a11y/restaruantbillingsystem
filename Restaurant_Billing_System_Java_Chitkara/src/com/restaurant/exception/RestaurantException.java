package com.restaurant.exception;

/**
 * RestaurantException - Base checked exception for all business-logic errors.
 * 
 * Chitkara Syllabus Concepts Covered:
 * - Exception Handling: Creating User-Defined (Custom) Checked Exceptions
 * - Subclassing java.lang.Exception
 * - Overloading constructors with message and cause
 */
public class RestaurantException extends Exception {
    public RestaurantException(String message) {
        super(message);
    }

    public RestaurantException(String message, Throwable cause) {
        super(message, cause);
    }
}
