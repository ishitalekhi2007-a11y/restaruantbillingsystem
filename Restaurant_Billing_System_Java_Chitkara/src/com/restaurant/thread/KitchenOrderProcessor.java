package com.restaurant.thread;

import com.restaurant.model.KitchenOrderTicket;

/**
 * KitchenOrderProcessor - Background worker thread representing Chef food preparation.
 * 
 * Chitkara Syllabus Concepts Covered:
 * - Multi-threading: Subclassing java.lang.Thread
 * - Thread lifecycle: start(), run(), sleep(), interrupt()
 * - Daemon threads & safe stopping
 */
public class KitchenOrderProcessor extends Thread {
    private final SharedKitchenQueue kitchenQueue;
    private final String chefName;
    private volatile boolean running = true;

    public KitchenOrderProcessor(String chefName, SharedKitchenQueue kitchenQueue) {
        super(chefName);
        this.chefName = chefName;
        this.kitchenQueue = kitchenQueue;
        // Mark as daemon so it does not block console shutdown
        this.setDaemon(true);
    }

    @Override
    public void run() {
        System.out.println("[CHEF THREAD STARTED] " + chefName + " is ready at the kitchen station.");
        try {
            while (running) {
                KitchenOrderTicket ticket = kitchenQueue.takeTicket();
                if (ticket == null) {
                    break; // Queue stopped
                }

                System.out.println("\n[CHEF " + chefName + " PREPARING] " + ticket);
                // Simulate cooking time with Thread.sleep
                Thread.sleep(1200); 

                System.out.println("[CHEF " + chefName + " READY] Food for Table #" + 
                        ticket.getTableNumber() + " (Ticket #" + ticket.getTicketId() + ") is cooked and ready to serve!\n");
            }
        } catch (InterruptedException e) {
            System.out.println("[CHEF " + chefName + "] Kitchen shift ended.");
        }
    }

    public void stopProcessor() {
        this.running = false;
        this.interrupt();
    }
}
