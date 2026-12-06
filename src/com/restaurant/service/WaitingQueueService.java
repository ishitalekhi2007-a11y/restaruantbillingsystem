package com.restaurant.service;

import com.restaurant.model.Customer;

import java.util.LinkedList;
import java.util.Queue;

/**
 * WaitingQueueService - Manages customer waiting list when dining tables are full.
 * 
 * Chitkara Syllabus Concepts Covered:
 * - Collections: Queue Interface implemented via LinkedList
 * - FIFO (First-In, First-Out) operations: offer(), poll(), peek()
 */
public class WaitingQueueService {
    // Queue implementation using LinkedList
    private Queue<Customer> waitingQueue = new LinkedList<>();

    /**
     * Adds customer to the end of the waiting queue.
     */
    public void addCustomerToWaitlist(Customer customer) {
        if (customer != null) {
            waitingQueue.offer(customer); // Queue offer
            System.out.println("[WAITING LIST] Added to queue: " + customer.getName() + " (Position: #" + waitingQueue.size() + ")");
        }
    }

    /**
     * Retrieves and removes the next customer waiting in line.
     */
    public Customer callNextCustomer() {
        return waitingQueue.poll(); // Queue poll
    }

    /**
     * Inspects next customer without removing them from queue.
     */
    public Customer peekNextCustomer() {
        return waitingQueue.peek(); // Queue peek
    }

    public int getWaitingCount() {
        return waitingQueue.size();
    }

    public boolean hasWaitingCustomers() {
        return !waitingQueue.isEmpty();
    }

    public void displayWaitlist() {
        System.out.println("\n--- Current Table Waiting Queue (FIFO) ---");
        if (waitingQueue.isEmpty()) {
            System.out.println("No customers currently waiting. Tables available!");
            return;
        }

        int pos = 1;
        for (Customer c : waitingQueue) {
            System.out.println(" #" + pos++ + " -> " + c);
        }
    }
}
