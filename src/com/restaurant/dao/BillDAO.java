package com.restaurant.dao;

import com.restaurant.config.DBConnection;
import com.restaurant.discount.Discount;
import com.restaurant.discount.FlatDiscount;
import com.restaurant.exception.DatabaseOperationException;
import com.restaurant.model.Bill;
import com.restaurant.model.Order;
import com.restaurant.model.enums.PaymentStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * BillDAO - Data Access Object for Bills with JDBC Transactions.
 * 
 * Chitkara Syllabus Concepts Covered:
 * - JDBC Transactions:
 *     - setAutoCommit(false) -> Starts atomic transaction block
 *     - commit()             -> Permanently applies all changes on success
 *     - rollback()           -> Undoes all partial changes if any error occurs
 * - PreparedStatement parameterization
 * - try-catch-finally block with clean resource management
 */
public class BillDAO {
    private OrderDAO orderDAO = new OrderDAO();

    /**
     * Executes an atomic ACID transaction for billing:
     * 1. Inserts finalized bill record into 'bills' table
     * 2. Updates order status to 'BILLED' in 'orders' table
     * 3. Frees dining table (status = 'AVAILABLE') in 'tables' table
     * 4. Updates customer loyalty points in 'customers' table (if applicable)
     * 
     * All 4 operations must succeed together; otherwise, rollback() is triggered.
     * 
     * @param bill the Bill to settle
     * @return true if transaction commits successfully
     * @throws DatabaseOperationException if transaction fails and rolls back
     */
    public boolean settleBillTransaction(Bill bill) throws DatabaseOperationException {
        Connection conn = null;
        PreparedStatement pstmtBill = null;
        PreparedStatement pstmtOrder = null;
        PreparedStatement pstmtTable = null;
        PreparedStatement pstmtCustomer = null;

        String insertBillSql = "INSERT INTO bills (order_id, subtotal, discount_type, discount_amount, " +
                               "tax_amount, final_amount, payment_status, payment_method) " +
                               "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String updateOrderSql = "UPDATE orders SET order_status = 'BILLED' WHERE order_id = ?";
        String updateTableSql = "UPDATE tables SET status = 'AVAILABLE' WHERE table_number = ?";
        String updateCustPointsSql = "UPDATE customers SET loyalty_points = loyalty_points + ? WHERE customer_id = ?";

        try {
            // Step 1: Obtain Connection
            conn = DBConnection.getConnection();

            // Step 2: Disable auto-commit to start a transaction boundary
            conn.setAutoCommit(false);
            System.out.println("[TRANSACTION BEGIN] Started billing transaction for Order #" + bill.getOrder().getOrderId());

            // 1. Insert Bill
            pstmtBill = conn.prepareStatement(insertBillSql, Statement.RETURN_GENERATED_KEYS);
            pstmtBill.setInt(1, bill.getOrder().getOrderId());
            pstmtBill.setDouble(2, bill.getSubtotal());
            String discCode = (bill.getDiscount() != null) ? bill.getDiscount().getDiscountCode() : "NONE";
            pstmtBill.setString(3, discCode);
            pstmtBill.setDouble(4, bill.getDiscountAmount());
            pstmtBill.setDouble(5, bill.getTaxAmount());
            pstmtBill.setDouble(6, bill.getFinalAmount());
            pstmtBill.setString(7, PaymentStatus.PAID.name());
            pstmtBill.setString(8, bill.getPaymentMethod());

            int billInserted = pstmtBill.executeUpdate();
            if (billInserted == 0) {
                throw new SQLException("Failed to insert bill record, rolling back.");
            }

            try (ResultSet generatedKeys = pstmtBill.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    bill.setBillId(generatedKeys.getInt(1));
                }
            }

            // 2. Update Order status to 'BILLED'
            pstmtOrder = conn.prepareStatement(updateOrderSql);
            pstmtOrder.setInt(1, bill.getOrder().getOrderId());
            int orderUpdated = pstmtOrder.executeUpdate();
            if (orderUpdated == 0) {
                throw new SQLException("Failed to update order status to BILLED, rolling back.");
            }

            // 3. Update Table status to 'AVAILABLE'
            pstmtTable = conn.prepareStatement(updateTableSql);
            pstmtTable.setInt(1, bill.getOrder().getTableNumber());
            int tableUpdated = pstmtTable.executeUpdate();
            if (tableUpdated == 0) {
                throw new SQLException("Failed to free table #" + bill.getOrder().getTableNumber() + ", rolling back.");
            }

            // 4. If customer exists, calculate earned points and update
            if (bill.getOrder().getCustomer() != null && bill.getOrder().getCustomer().getCustomerId() > 0) {
                int earnedPoints = bill.getOrder().getCustomer().calculateEarnedPoints(bill.getFinalAmount());
                if (earnedPoints > 0) {
                    pstmtCustomer = conn.prepareStatement(updateCustPointsSql);
                    pstmtCustomer.setInt(1, earnedPoints);
                    pstmtCustomer.setInt(2, bill.getOrder().getCustomer().getCustomerId());
                    pstmtCustomer.executeUpdate();
                    bill.getOrder().getCustomer().addLoyaltyPoints(earnedPoints);
                    System.out.println("[LOYALTY] Awarded " + earnedPoints + " points to " + bill.getOrder().getCustomer().getName());
                }
            }

            // Step 3: All steps succeeded -> Commit transaction!
            conn.commit();
            bill.setPaymentStatus(PaymentStatus.PAID);
            System.out.println("[TRANSACTION COMMIT] Billing transaction committed successfully for Bill #" + bill.getBillId());
            return true;

        } catch (SQLException e) {
            // Step 4: If any SQL step failed -> Rollback transaction to maintain consistency!
            if (conn != null) {
                try {
                    System.err.println("[TRANSACTION ROLLBACK] Error occurred: " + e.getMessage());
                    conn.rollback();
                    System.err.println("[TRANSACTION ROLLBACK] Successfully rolled back all partial updates.");
                } catch (SQLException rollbackEx) {
                    System.err.println("[FATAL] Rollback failed: " + rollbackEx.getMessage());
                }
            }
            throw new DatabaseOperationException("Billing transaction failed and was rolled back: " + e.getMessage(), e);

        } finally {
            // Step 5: Clean up and restore auto-commit mode
            try {
                if (pstmtBill != null) pstmtBill.close();
                if (pstmtOrder != null) pstmtOrder.close();
                if (pstmtTable != null) pstmtTable.close();
                if (pstmtCustomer != null) pstmtCustomer.close();
                if (conn != null) {
                    conn.setAutoCommit(true); // reset default
                    conn.close();
                }
            } catch (SQLException closeEx) {
                System.err.println("Error closing transaction resources: " + closeEx.getMessage());
            }
        }
    }

    /**
     * Retrieves all recorded bills for reporting.
     */
    public List<Bill> getAllBills() throws DatabaseOperationException {
        List<Bill> list = new ArrayList<>();
        String sql = "SELECT bill_id, order_id, subtotal, discount_type, discount_amount, tax_amount, " +
                     "final_amount, payment_status, payment_method, billed_at FROM bills ORDER BY bill_id DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int billId = rs.getInt("bill_id");
                int orderId = rs.getInt("order_id");
                double subtotal = rs.getDouble("subtotal");
                String discType = rs.getString("discount_type");
                double discAmount = rs.getDouble("discount_amount");
                double taxAmount = rs.getDouble("tax_amount");
                double finalAmount = rs.getDouble("final_amount");
                String payStatus = rs.getString("payment_status");
                String payMethod = rs.getString("payment_method");
                Timestamp billedAt = rs.getTimestamp("billed_at");

                Order order = orderDAO.getOrderById(orderId);
                Discount discount = "NONE".equalsIgnoreCase(discType) ? null : new FlatDiscount(discType, discAmount, 0);

                Bill bill = new Bill(billId, order, discount, 5.0, payMethod);
                bill.setPaymentStatus(PaymentStatus.valueOf(payStatus.toUpperCase()));
                bill.setBilledAt(billedAt);
                list.add(bill);
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to retrieve bill history from database", e);
        }
        return list;
    }
}
