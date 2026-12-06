package com.restaurant.service;

import com.restaurant.config.DBConnection;
import com.restaurant.dao.OrderDAO;
import com.restaurant.exception.DatabaseOperationException;
import com.restaurant.exception.InvalidOrderException;
import com.restaurant.exception.MenuItemNotFoundException;
import com.restaurant.model.*;
import com.restaurant.model.enums.OrderStatus;
import com.restaurant.thread.SharedKitchenQueue;

import java.util.*;

/**
 * OrderService - Manages Customer Orders, Line Items, and Kitchen Routing.
 * 
 * Chitkara Syllabus Concepts Covered:
 * - Collections:
 *     - ArrayList: Storage of order items
 *     - HashMap: Table-to-Active-Order tracking
 *     - LinkedHashMap: Maintains exact chronological sequence of dishes ordered
 *     - Iterator & ListIterator: Safe removal and reverse iteration
 * - Exception Handling: InvalidOrderException, MenuItemNotFoundException
 * - Thread Communication: Enqueues KitchenOrderTicket into SharedKitchenQueue
 */
public class OrderService {
    private OrderDAO orderDAO = new OrderDAO();
    private MenuService menuService;
    private SharedKitchenQueue kitchenQueue;

    // Active orders mapped by table number
    private Map<Integer, Order> activeOrders = new HashMap<>();

    // LinkedHashMap preserving the order in which items were placed
    private LinkedHashMap<Integer, Integer> orderedItemsSequence = new LinkedHashMap<>();

    private boolean useDatabase = false;

    public OrderService(MenuService menuService, SharedKitchenQueue kitchenQueue) {
        this.menuService = menuService;
        this.kitchenQueue = kitchenQueue;
        this.useDatabase = DBConnection.isDatabaseAvailable();
    }

    /**
     * Starts a new order for a table.
     */
    public Order createOrder(int tableNumber, Customer customer) {
        Order order = new Order(tableNumber, customer);
        activeOrders.put(tableNumber, order);

        if (useDatabase) {
            try {
                orderDAO.createOrder(order);
            } catch (DatabaseOperationException e) {
                System.err.println("[WARN] Order DB sync failed: " + e.getMessage());
            }
        }
        return order;
    }

    public Order getActiveOrder(int tableNumber) {
        return activeOrders.get(tableNumber);
    }

    /**
     * Adds an item to the table's active order.
     */
    public void addItemToOrder(int tableNumber, int itemId, int quantity) 
            throws InvalidOrderException, MenuItemNotFoundException {

        Order order = activeOrders.get(tableNumber);
        if (order == null || order.getStatus() != OrderStatus.ACTIVE) {
            throw new InvalidOrderException("No active order found for Table #" + tableNumber);
        }

        MenuItem item = menuService.getItemById(itemId);
        if (!item.isAvailable()) {
            throw new InvalidOrderException("Item '" + item.getName() + "' is currently OUT OF STOCK!");
        }

        order.addItem(item, quantity);
        orderedItemsSequence.put(itemId, quantity); // LinkedHashMap retains sequence

        if (useDatabase && order.getOrderId() > 0) {
            try {
                orderDAO.addOrderItem(order.getOrderId(), new OrderItem(item, quantity));
            } catch (DatabaseOperationException e) {
                System.err.println("[WARN] DB item sync failed: " + e.getMessage());
            }
        }

        // Send KOT to Kitchen Queue (Chef thread)
        if (kitchenQueue != null) {
            boolean isVIP = (order.getCustomer() instanceof VIPCustomer);
            List<OrderItem> currentBatch = Collections.singletonList(new OrderItem(item, quantity));
            KitchenOrderTicket kot = new KitchenOrderTicket(order.getOrderId(), tableNumber, currentBatch, isVIP);
            kitchenQueue.addTicket(kot);
        }
    }

    /**
     * Removes an item from the order using Iterator.
     */
    public boolean removeItemFromOrder(int tableNumber, int itemId) throws InvalidOrderException {
        Order order = activeOrders.get(tableNumber);
        if (order == null) {
            throw new InvalidOrderException("No active order found for Table #" + tableNumber);
        }

        boolean removed = order.removeItemById(itemId);
        if (removed && useDatabase && order.getOrderId() > 0) {
            try {
                orderDAO.removeOrderItem(order.getOrderId(), itemId);
            } catch (DatabaseOperationException e) {
                System.err.println("[WARN] DB remove item sync failed: " + e.getMessage());
            }
        }
        return removed;
    }

    /**
     * Demonstrates ListIterator: Displays items in reverse order.
     */
    public String displayOrderInReverse(int tableNumber) throws InvalidOrderException {
        Order order = activeOrders.get(tableNumber);
        if (order == null) {
            throw new InvalidOrderException("No active order found for Table #" + tableNumber);
        }
        return order.getItemsInReverseOrder();
    }

    /**
     * Demonstrates LinkedHashMap: Displays items in the order they were inserted.
     */
    public void displayOrderedSequence() {
        System.out.println("\n--- Items Ordered Sequence Today (LinkedHashMap) ---");
        for (Map.Entry<Integer, Integer> entry : orderedItemsSequence.entrySet()) {
            try {
                MenuItem mi = menuService.getItemById(entry.getKey());
                System.out.println(" -> " + mi.getName() + " (Qty: " + entry.getValue() + ")");
            } catch (MenuItemNotFoundException ignored) {}
        }
    }

    public void completeOrder(int tableNumber) {
        activeOrders.remove(tableNumber);
    }
}
