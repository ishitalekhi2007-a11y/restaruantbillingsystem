package com.restaurant.service;

import com.restaurant.config.DBConnection;
import com.restaurant.dao.BillDAO;
import com.restaurant.discount.Discount;
import com.restaurant.exception.DatabaseOperationException;
import com.restaurant.exception.InsufficientPaymentException;
import com.restaurant.exception.InvalidOrderException;
import com.restaurant.exception.TableNotFoundException;
import com.restaurant.model.Bill;
import com.restaurant.model.Order;
import com.restaurant.model.enums.OrderStatus;
import com.restaurant.model.enums.PaymentStatus;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * BillingService - Manages Bill Generation, Taxes, Discounts, and Settlement Transactions.
 * 
 * Chitkara Syllabus Concepts Covered:
 * - Collections: LinkedList for chronologically maintaining billing audit trail
 * - OOP: Polymorphic discount application via Discount base class
 * - Exceptions: InsufficientPaymentException, InvalidOrderException
 * - JDBC Transactions: Coordinates ACID commit and rollback via BillDAO
 */
public class BillingService {
    private BillDAO billDAO = new BillDAO();
    private TableService tableService;
    private OrderService orderService;

    // Demonstrates LinkedList: Efficient insertion at head for recent audit history
    private LinkedList<Bill> auditHistory = new LinkedList<>();
    private boolean useDatabase = false;

    public BillingService(TableService tableService, OrderService orderService) {
        this.tableService = tableService;
        this.orderService = orderService;
        this.useDatabase = DBConnection.isDatabaseAvailable();
    }

    /**
     * Generates a preview bill for an active table order.
     */
    public Bill generatePreviewBill(int tableNumber, Discount discount) throws InvalidOrderException {
        Order order = orderService.getActiveOrder(tableNumber);
        if (order == null || order.getItems().isEmpty()) {
            throw new InvalidOrderException("Cannot generate bill: Order for Table #" + tableNumber + " is empty or does not exist!");
        }

        Bill bill = new Bill(order, discount);
        return bill;
    }

    /**
     * Settles bill payment using ACID transactions:
     * - Validates payment amount
     * - Executes database transaction (Commit / Rollback)
     * - Updates LinkedList audit log
     * - Frees the table and closes active order
     */
    public Bill settleBill(Bill bill, double amountPaid, String paymentMethod) 
            throws InsufficientPaymentException, DatabaseOperationException, TableNotFoundException {

        if (amountPaid < bill.getFinalAmount()) {
            throw new InsufficientPaymentException(bill.getFinalAmount(), amountPaid);
        }

        bill.setPaymentMethod(paymentMethod);
        bill.setPaymentStatus(PaymentStatus.PAID);

        // Perform Database Transaction if DB is connected
        if (useDatabase) {
            billDAO.settleBillTransaction(bill); // Triggers setAutoCommit(false), commit(), rollback()
        } else {
            // In-Memory Fallback Settlement
            bill.getOrder().setStatus(OrderStatus.BILLED);
            tableService.releaseTable(bill.getOrder().getTableNumber());
            if (bill.getOrder().getCustomer() != null) {
                int pts = bill.getOrder().getCustomer().calculateEarnedPoints(bill.getFinalAmount());
                bill.getOrder().getCustomer().addLoyaltyPoints(pts);
            }
        }

        // Add to LinkedList audit log (addFirst puts recent bill at the top)
        auditHistory.addFirst(bill);

        // Remove from active orders in memory
        orderService.completeOrder(bill.getOrder().getTableNumber());

        return bill;
    }

    /**
     * Demonstrates LinkedList: Returns recent bills history.
     */
    public List<Bill> getAuditHistory() {
        return Collections.unmodifiableList(auditHistory);
    }

    public void displayAuditSummary() {
        System.out.println("\n========================================================");
        System.out.println("            RECENT BILLING AUDIT HISTORY (LinkedList)   ");
        System.out.println("========================================================");
        if (auditHistory.isEmpty()) {
            System.out.println("No settled bills in current shift.");
            return;
        }

        double totalRevenue = 0.0;
        for (Bill b : auditHistory) {
            System.out.printf("Bill #%-4d | Order #%-4d | Table #%-2d | Final: Rs. %8.2f | %s\n",
                    b.getBillId(), b.getOrder().getOrderId(), b.getOrder().getTableNumber(),
                    b.getFinalAmount(), b.getPaymentMethod());
            totalRevenue += b.getFinalAmount();
        }
        System.out.println("--------------------------------------------------------");
        System.out.printf("Total Shift Revenue Generated: Rs. %.2f\n", totalRevenue);
        System.out.println("========================================================\n");
    }
}
