package com.restaurant.thread;

import com.restaurant.model.KitchenOrderTicket;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * SharedKitchenQueue - Thread-safe synchronized queue for Kitchen Order Tickets (KOT).
 * 
 * Chitkara Syllabus Concepts Covered:
 * - Collections: Deque (ArrayDeque) for double-ended priority queue
 * - Multi-threading & Synchronization:
 *     - synchronized methods for thread safety
 *     - wait() and notifyAll() for inter-thread communication
 *     - Producer-Consumer design pattern
 */
public class SharedKitchenQueue {
    // Double-ended queue: regular orders at the back, VIP rush orders at the front
    private final Deque<KitchenOrderTicket> queue = new ArrayDeque<>();
    private boolean active = true;

    /**
     * Producer method: Adds a kitchen ticket to the queue in a thread-safe manner.
     */
    public synchronized void addTicket(KitchenOrderTicket ticket) {
        if (ticket.isVIPRush()) {
            queue.addFirst(ticket); // VIP Priority to front of Deque
            System.out.println("[KITCHEN QUEUE] VIP Rush Order added to FRONT of queue: " + ticket);
        } else {
            queue.addLast(ticket);  // Standard order added to BACK of Deque
            System.out.println("[KITCHEN QUEUE] Standard Order added to back of queue: " + ticket);
        }
        notifyAll(); // Wake up any waiting chef worker threads
    }

    /**
     * Consumer method: Retrieves next kitchen ticket. Waits if queue is empty.
     */
    public synchronized KitchenOrderTicket takeTicket() throws InterruptedException {
        while (queue.isEmpty() && active) {
            wait(); // Release lock and wait until a ticket is added
        }
        if (!active && queue.isEmpty()) {
            return null;
        }
        return queue.pollFirst(); // Remove from front of Deque
    }

    public synchronized int getPendingCount() {
        return queue.size();
    }

    public synchronized void stopQueue() {
        this.active = false;
        notifyAll(); // Wake up threads so they can gracefully exit
    }

    public synchronized boolean isActive() {
        return active;
    }
}
