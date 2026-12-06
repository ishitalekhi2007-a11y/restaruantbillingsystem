package com.restaurant.model;

import java.util.Date;
import java.util.List;

/**
 * KitchenOrderTicket (KOT) - Used to route orders to the kitchen queue.
 * 
 * Chitkara Syllabus:
 * - Object encapsulation
 * - Queue/Deque model item
 */
public class KitchenOrderTicket {
    private static int ticketCounter = 1;

    private int ticketId;
    private int orderId;
    private int tableNumber;
    private List<OrderItem> items;
    private boolean isVIPRush;
    private Date createdAt;

    public KitchenOrderTicket(int orderId, int tableNumber, List<OrderItem> items, boolean isVIPRush) {
        this.ticketId = ticketCounter++;
        this.orderId = orderId;
        this.tableNumber = tableNumber;
        this.items = items;
        this.isVIPRush = isVIPRush;
        this.createdAt = new Date();
    }

    public int getTicketId() { return ticketId; }
    public int getOrderId() { return orderId; }
    public int getTableNumber() { return tableNumber; }
    public List<OrderItem> getItems() { return items; }
    public boolean isVIPRush() { return isVIPRush; }
    public Date getCreatedAt() { return createdAt; }

    @Override
    public String toString() {
        return String.format("KOT #%d [%s] Table #%d (Order #%d) - %d items at %tT",
                ticketId, (isVIPRush ? "RUSH-VIP" : "NORMAL"), tableNumber, orderId, 
                (items != null ? items.size() : 0), createdAt);
    }
}
