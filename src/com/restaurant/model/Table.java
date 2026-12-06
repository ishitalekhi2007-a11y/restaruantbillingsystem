package com.restaurant.model;

import com.restaurant.model.enums.TableStatus;

/**
 * Table - Represents a dining table inside the restaurant.
 * 
 * Chitkara Syllabus Concepts Covered:
 * - OOP: Encapsulation (private fields, public getters/setters)
 * - Constructor overloading & Constructor chaining using 'this(...)'
 * - 'this' keyword for disambiguation
 * - Static validation array
 */
public class Table {
    private int tableId;
    private int tableNumber;
    private int capacity;
    private TableStatus status;

    // Static array representing standard allowed table seating capacities
    public static final int[] STANDARD_CAPACITIES = {2, 4, 6, 8, 10, 12};

    // Default Constructor: Chaining to parameterized constructor using this(...)
    public Table() {
        this(0, 0, 4, TableStatus.AVAILABLE);
    }

    // Constructor with tableNumber and capacity (defaults status to AVAILABLE)
    public Table(int tableNumber, int capacity) {
        this(0, tableNumber, capacity, TableStatus.AVAILABLE);
    }

    // Full Parameterized Constructor
    public Table(int tableId, int tableNumber, int capacity, TableStatus status) {
        this.tableId = tableId;
        this.tableNumber = tableNumber;
        this.capacity = capacity;
        this.status = (status != null) ? status : TableStatus.AVAILABLE;
    }

    // Getters and Setters demonstrating 'this' keyword
    public int getTableId() {
        return this.tableId;
    }

    public void setTableId(int tableId) {
        this.tableId = tableId;
    }

    public int getTableNumber() {
        return this.tableNumber;
    }

    public void setTableNumber(int tableNumber) {
        this.tableNumber = tableNumber;
    }

    public int getCapacity() {
        return this.capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public TableStatus getStatus() {
        return this.status;
    }

    public void setStatus(TableStatus status) {
        this.status = status;
    }

    public boolean isAvailable() {
        return this.status == TableStatus.AVAILABLE;
    }

    @Override
    public String toString() {
        return String.format("Table #%-2d | Capacity: %-2d seats | Status: %-10s", 
                tableNumber, capacity, status);
    }
}
