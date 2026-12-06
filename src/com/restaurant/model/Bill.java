package com.restaurant.model;

import com.restaurant.discount.Discount;
import com.restaurant.model.enums.PaymentStatus;
import java.util.Date;

/**
 * Bill - Represents the finalized financial statement for an order.
 * 
 * Chitkara Syllabus Concepts Covered:
 * - OOP: Interface implementation (implements Billable)
 * - Polymorphism: Uses abstract Discount class dynamically
 * - static fields & static constants
 * - String manipulation & StringBuilder for receipt generation
 * - Constructor chaining
 */
public class Bill implements Billable {
    private static int billCounter = 2000;

    // Supported Payment Methods Array
    public static final String[] PAYMENT_METHODS = {"CASH", "CARD", "UPI", "NET_BANKING"};

    private int billId;
    private Order order;
    private double subtotal;
    private Discount discount;
    private double discountAmount;
    private double taxRate; // in percentage, e.g. 5.0%
    private double taxAmount;
    private double finalAmount;
    private PaymentStatus paymentStatus;
    private String paymentMethod;
    private Date billedAt;

    // Default Constructor chaining
    public Bill() {
        this(null, null);
    }

    // Overloaded Constructor for an order with optional discount
    public Bill(Order order, Discount discount) {
        this(++billCounter, order, discount, DEFAULT_GST_RATE, "CASH");
    }

    // Full Parameterized Constructor
    public Bill(int billId, Order order, Discount discount, double taxRate, String paymentMethod) {
        this.billId = billId;
        this.order = order;
        this.discount = discount;
        this.taxRate = (taxRate >= 0) ? taxRate : DEFAULT_GST_RATE;
        this.paymentMethod = (paymentMethod != null) ? paymentMethod.toUpperCase() : "CASH";
        this.paymentStatus = PaymentStatus.PENDING;
        this.billedAt = new Date();

        recomputeAmounts();
    }

    /**
     * Recalculates subtotal, discount, taxes, and final payable amount.
     */
    public void recomputeAmounts() {
        if (order != null) {
            this.subtotal = order.calculateSubtotal();
        } else {
            this.subtotal = 0.0;
        }

        // Polymorphic discount calculation
        if (this.discount != null) {
            this.discountAmount = this.discount.calculateDiscount(this.subtotal);
        } else {
            this.discountAmount = 0.0;
        }

        double taxableAmount = Math.max(0.0, this.subtotal - this.discountAmount);
        this.taxAmount = taxableAmount * (this.taxRate / 100.0);
        this.finalAmount = taxableAmount + this.taxAmount;
    }

    // Billable Interface Implementation
    @Override
    public double calculateSubtotal() { return this.subtotal; }

    @Override
    public double calculateDiscountAmount() { return this.discountAmount; }

    @Override
    public double calculateTaxAmount() { return this.taxAmount; }

    @Override
    public double calculateFinalAmount() { return this.finalAmount; }

    @Override
    public String generateReceipt() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n======================================================\n");
        sb.append("                 CHITKARA GRAND BISTRO                \n");
        sb.append("             Programming in Java Final Project        \n");
        sb.append("======================================================\n");
        sb.append(String.format("Bill ID      : #%-8d Date: %tF %<tT\n", billId, billedAt));
        if (order != null) {
            sb.append(String.format("Order ID     : #%-8d Table Number: #%d\n", order.getOrderId(), order.getTableNumber()));
            if (order.getCustomer() != null) {
                sb.append(String.format("Customer     : %-15s [%s]\n", 
                        order.getCustomer().getName(), order.getCustomer().getCustomerType()));
            }
        }
        sb.append("------------------------------------------------------\n");
        sb.append(String.format("%-24s %5s %10s %10s\n", "Item Name", "Qty", "Rate", "Amount"));
        sb.append("------------------------------------------------------\n");

        if (order != null && order.getItems() != null) {
            for (OrderItem oi : order.getItems()) {
                String name = oi.getMenuItem().getName();
                if (name.length() > 24) name = name.substring(0, 21) + "...";
                sb.append(String.format("%-24s %5d %10.2f %10.2f\n", 
                        name, oi.getQuantity(), oi.getUnitPrice(), oi.getSubtotal()));
            }
        }

        sb.append("------------------------------------------------------\n");
        sb.append(String.format("%-40s: Rs. %10.2f\n", "Subtotal", subtotal));

        if (discount != null && discountAmount > 0) {
            sb.append(String.format("%-40s: -Rs. %9.2f\n", "Discount (" + discount.getDiscountCode() + ")", discountAmount));
        }

        double cgst = taxAmount / 2.0;
        double sgst = taxAmount / 2.0;
        sb.append(String.format("%-40s: Rs. %10.2f\n", String.format("CGST (%.1f%%)", taxRate / 2.0), cgst));
        sb.append(String.format("%-40s: Rs. %10.2f\n", String.format("SGST (%.1f%%)", taxRate / 2.0), sgst));
        sb.append("======================================================\n");
        sb.append(String.format("%-40s: Rs. %10.2f\n", "TOTAL PAYABLE AMOUNT", finalAmount));
        sb.append("======================================================\n");
        sb.append(String.format("Payment Mode : %-15s Status: %s\n", paymentMethod, paymentStatus));
        sb.append("======================================================\n");
        sb.append("            Thank You! Visit Us Again!                \n");
        sb.append("======================================================\n");
        return sb.toString();
    }

    @Override
    public void printReceipt() {
        System.out.println(generateReceipt());
    }

    // Getters and Setters
    public int getBillId() { return billId; }
    public void setBillId(int billId) { this.billId = billId; }

    public Order getOrder() { return order; }
    public void setOrder(Order order) { 
        this.order = order;
        recomputeAmounts();
    }

    public Discount getDiscount() { return discount; }
    public void setDiscount(Discount discount) { 
        this.discount = discount;
        recomputeAmounts();
    }

    public double getSubtotal() { return subtotal; }
    public double getDiscountAmount() { return discountAmount; }
    public double getTaxRate() { return taxRate; }
    public double getTaxAmount() { return taxAmount; }
    public double getFinalAmount() { return finalAmount; }

    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public Date getBilledAt() { return billedAt; }
    public void setBilledAt(Date billedAt) { this.billedAt = billedAt; }

    @Override
    public String toString() {
        return String.format("Bill #%-4d | Order #%-4d | Subtotal: Rs. %-8.2f | Final: Rs. %-8.2f | Status: %s",
                billId, (order != null ? order.getOrderId() : 0), subtotal, finalAmount, paymentStatus);
    }
}
