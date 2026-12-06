package com.restaurant;

import com.restaurant.discount.*;
import com.restaurant.exception.*;
import com.restaurant.model.*;
import com.restaurant.service.*;
import com.restaurant.test.SystemVerificationTest;
import com.restaurant.thread.KitchenOrderProcessor;
import com.restaurant.thread.SharedKitchenQueue;

import java.util.List;
import java.util.Scanner;

/**
 * Main - Console Entry Point for Chitkara University Java Project.
 * Restaurant Billing and Table Management System.
 * 
 * Features:
 * - Table Allocation & Availability Tracking
 * - Menu Management with Comparable & Comparators
 * - Customer Order Processing with Iterators & ListIterators
 * - Billing with Polymorphic Discounts & GST Taxes
 * - Payment Settlement with ACID Transactions (Commit/Rollback)
 * - Waiting Queue (FIFO)
 * - Background Chef Thread with Synchronized Kitchen Queue (Deque)
 * - Shift Audit and Analytics using Collections
 */
public class Main {
    private static Scanner scanner = new Scanner(System.in);

    private static TableService tableService;
    private static MenuService menuService;
    private static WaitingQueueService waitingQueueService;
    private static SharedKitchenQueue kitchenQueue;
    private static KitchenOrderProcessor chefThread;
    private static OrderService orderService;
    private static BillingService billingService;

    public static void main(String[] args) {
        initializeSystem();

        System.out.println("\n*******************************************************************************");
        System.out.println("*          WELCOME TO CHITKARA GRAND BISTRO & RESTAURANT SYSTEM               *");
        System.out.println("*          Department of Computer Science & Engineering - Core Java           *");
        System.out.println("*******************************************************************************");

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readIntInput("Enter your choice (1-9): ");

            try {
                switch (choice) {
                    case 1:
                        handleTableManagement();
                        break;
                    case 2:
                        handleMenuManagement();
                        break;
                    case 3:
                        handleOrderManagement();
                        break;
                    case 4:
                        handleBillingAndSettlement();
                        break;
                    case 5:
                        handleWaitingQueue();
                        break;
                    case 6:
                        handleKitchenStatus();
                        break;
                    case 7:
                        handleShiftAnalytics();
                        break;
                    case 8:
                        System.out.println("\n[SYSTEM] Launching Automated Syllabus Verification Suite...\n");
                        SystemVerificationTest.main(new String[]{});
                        break;
                    case 9:
                        System.out.println("\nThank you for using Chitkara Grand Bistro Management System. Goodbye!");
                        running = false;
                        shutdownSystem();
                        break;
                    default:
                        System.out.println("[ERROR] Invalid selection! Please enter a number between 1 and 9.");
                }
            } catch (Exception e) {
                System.out.println("\n[SYSTEM NOTICE] " + e.getMessage());
            }
        }
    }

    private static void initializeSystem() {
        tableService = new TableService();
        menuService = new MenuService();
        waitingQueueService = new WaitingQueueService();

        // Initialize Background Kitchen Thread
        kitchenQueue = new SharedKitchenQueue();
        chefThread = new KitchenOrderProcessor("Chef Vikas Khanna", kitchenQueue);
        chefThread.start();

        orderService = new OrderService(menuService, kitchenQueue);
        billingService = new BillingService(tableService, orderService);
    }

    private static void shutdownSystem() {
        if (chefThread != null) {
            chefThread.stopProcessor();
        }
        if (kitchenQueue != null) {
            kitchenQueue.stopQueue();
        }
    }

    private static void printMainMenu() {
        System.out.println("\n========================================================");
        System.out.println("                   MAIN NAVIGATION MENU                 ");
        System.out.println("========================================================");
        System.out.println(" 1. Dining Table Management (Floor Plan, Allocation)");
        System.out.println(" 2. Menu Catalog & Sorting (Comparable / Comparators)");
        System.out.println(" 3. Customer Order Management (Add/Remove Items, KOT)");
        System.out.println(" 4. Billing, Discounts & Payment (ACID Transactions)");
        System.out.println(" 5. Customer Waiting Queue (FIFO Queue)");
        System.out.println(" 6. Kitchen Order Ticket (KOT) Queue & Chef Status");
        System.out.println(" 7. Shift Reports & Collections Analytics");
        System.out.println(" 8. Run Automated Syllabus Verification Suite");
        System.out.println(" 9. Exit Application");
        System.out.println("========================================================");
    }

    // -------------------------------------------------------------------------
    // 1. Table Management
    // -------------------------------------------------------------------------
    private static void handleTableManagement() {
        System.out.println("\n--- Table Management ---");
        System.out.println("1. View Current Floor Plan (Availability Grid)");
        System.out.println("2. Allocate Table to Customer");
        System.out.println("3. Release Table Manually");
        System.out.println("4. View Tables Sorted by Capacity (Comparator)");
        int sub = readIntInput("Select an option (1-4): ");

        switch (sub) {
            case 1:
                tableService.displayFloorPlan();
                break;
            case 2:
                tableService.displayFloorPlan();
                int tableNum = readIntInput("Enter Table Number to allocate: ");
                try {
                    tableService.allocateTable(tableNum);
                    System.out.println("[SUCCESS] Table #" + tableNum + " has been successfully ALLOCATED!");
                } catch (TableNotFoundException | TableAlreadyOccupiedException e) {
                    System.err.println("[EXCEPTION] " + e.getMessage());
                }
                break;
            case 3:
                int relTable = readIntInput("Enter Table Number to release: ");
                try {
                    tableService.releaseTable(relTable);
                    System.out.println("[SUCCESS] Table #" + relTable + " is now marked AVAILABLE.");
                } catch (TableNotFoundException e) {
                    System.err.println("[EXCEPTION] " + e.getMessage());
                }
                break;
            case 4:
                System.out.println("\n--- Tables Sorted by Capacity (TableCapacityComparator) ---");
                List<Table> sortedTables = tableService.getTablesSortedByCapacity();
                for (Table t : sortedTables) {
                    System.out.println(t);
                }
                break;
            default:
                System.out.println("Invalid table option.");
        }
    }

    // -------------------------------------------------------------------------
    // 2. Menu Management
    // -------------------------------------------------------------------------
    private static void handleMenuManagement() {
        System.out.println("\n--- Menu Catalog & Sorting ---");
        System.out.println("1. View Full Menu (Categorized)");
        System.out.println("2. Sort Menu by Item ID (Comparable natural ordering)");
        System.out.println("3. Sort Menu by Price: Low to High (MenuItemPriceComparator)");
        System.out.println("4. Sort Menu by Price: High to Low (MenuItemPriceComparator)");
        System.out.println("5. Sort Menu Alphabetically by Name (MenuItemNameComparator)");
        System.out.println("6. Group Dishes by Price (TreeMap)");
        System.out.println("7. View Unique Categories (HashSet)");
        System.out.println("8. View Alphabetical Dish Names (TreeSet)");
        int sub = readIntInput("Select an option (1-8): ");

        switch (sub) {
            case 1:
                menuService.displayFullMenu();
                break;
            case 2:
                System.out.println("\n--- Menu Sorted by Item ID (Comparable) ---");
                for (MenuItem item : menuService.getItemsSortedById()) {
                    System.out.println(item);
                }
                break;
            case 3:
                System.out.println("\n--- Menu Sorted by Price (Low to High) ---");
                for (MenuItem item : menuService.getItemsSortedByPrice(true)) {
                    System.out.println(item);
                }
                break;
            case 4:
                System.out.println("\n--- Menu Sorted by Price (High to Low) ---");
                for (MenuItem item : menuService.getItemsSortedByPrice(false)) {
                    System.out.println(item);
                }
                break;
            case 5:
                System.out.println("\n--- Menu Sorted Alphabetically (Name Comparator) ---");
                for (MenuItem item : menuService.getItemsSortedByName()) {
                    System.out.println(item);
                }
                break;
            case 6:
                System.out.println("\n--- Menu Items Grouped by Price (TreeMap) ---");
                menuService.getItemsGroupedByPrice().forEach((price, items) -> {
                    System.out.printf("Rs. %6.2f -> ", price);
                    for (MenuItem m : items) {
                        System.out.print(m.getName() + ", ");
                    }
                    System.out.println();
                });
                break;
            case 7:
                System.out.println("\nUnique Menu Categories (HashSet) : " + menuService.getUniqueCategories());
                break;
            case 8:
                System.out.println("\nAlphabetical Dish Names (TreeSet): " + menuService.getSortedDishNames());
                break;
            default:
                System.out.println("Invalid menu option.");
        }
    }

    // -------------------------------------------------------------------------
    // 3. Order Management
    // -------------------------------------------------------------------------
    private static void handleOrderManagement() {
        System.out.println("\n--- Order Management ---");
        System.out.println("1. Create New Order for Table");
        System.out.println("2. Add Item to Table Order");
        System.out.println("3. Remove Item from Order (Iterator)");
        System.out.println("4. View Active Order Details");
        System.out.println("5. View Order Items in Reverse Order (ListIterator)");
        int sub = readIntInput("Select an option (1-5): ");

        switch (sub) {
            case 1:
                tableService.displayFloorPlan();
                int tableNum = readIntInput("Enter Table Number for order: ");
                Table table = tableService.getTable(tableNum);
                if (table == null) {
                    System.out.println("[ERROR] Table does not exist.");
                    return;
                }
                if (table.isAvailable()) {
                    try {
                        tableService.allocateTable(tableNum);
                    } catch (Exception e) {
                        System.err.println(e.getMessage());
                        return;
                    }
                }

                System.out.print("Enter Customer Name: ");
                String name = scanner.nextLine().trim();
                System.out.print("Enter Customer Phone: ");
                String phone = scanner.nextLine().trim();
                System.out.print("Is Customer a VIP Member? (y/n): ");
                String isVip = scanner.nextLine().trim();

                Customer customer = isVip.equalsIgnoreCase("y") 
                        ? new VIPCustomer(name, phone) 
                        : new RegularCustomer(name, phone);

                Order order = orderService.createOrder(tableNum, customer);
                System.out.println("[SUCCESS] Created Order #" + order.getOrderId() + " for Table #" + tableNum);
                break;

            case 2:
                int tNum = readIntInput("Enter Table Number: ");
                Order activeOrder = orderService.getActiveOrder(tNum);
                if (activeOrder == null) {
                    System.out.println("[ERROR] No active order for Table #" + tNum + ". Please create one first.");
                    return;
                }
                menuService.displayFullMenu();
                int itemId = readIntInput("Enter Menu Item ID to add: ");
                int qty = readIntInput("Enter Quantity: ");
                try {
                    orderService.addItemToOrder(tNum, itemId, qty);
                    System.out.println("[SUCCESS] Item added to order and routed to Kitchen Queue!");
                } catch (InvalidOrderException | MenuItemNotFoundException e) {
                    System.err.println("[EXCEPTION] " + e.getMessage());
                }
                break;

            case 3:
                int remTable = readIntInput("Enter Table Number: ");
                int remItem = readIntInput("Enter Item ID to remove: ");
                try {
                    boolean removed = orderService.removeItemFromOrder(remTable, remItem);
                    if (removed) {
                        System.out.println("[SUCCESS] Item safely removed from order using Iterator!");
                    } else {
                        System.out.println("[NOTICE] Item ID was not found in the current order.");
                    }
                } catch (InvalidOrderException e) {
                    System.err.println("[EXCEPTION] " + e.getMessage());
                }
                break;

            case 4:
                int viewTable = readIntInput("Enter Table Number: ");
                Order ord = orderService.getActiveOrder(viewTable);
                if (ord == null) {
                    System.out.println("No active order found for Table #" + viewTable);
                    return;
                }
                System.out.println("\n" + ord);
                System.out.println("Items in Order:");
                for (OrderItem oi : ord.getItems()) {
                    System.out.println(" * " + oi);
                }
                System.out.printf("Subtotal: Rs. %.2f\n", ord.calculateSubtotal());
                break;

            case 5:
                int revTable = readIntInput("Enter Table Number: ");
                try {
                    String rev = orderService.displayOrderInReverse(revTable);
                    System.out.println(rev);
                } catch (InvalidOrderException e) {
                    System.err.println("[EXCEPTION] " + e.getMessage());
                }
                break;

            default:
                System.out.println("Invalid order option.");
        }
    }

    // -------------------------------------------------------------------------
    // 4. Billing, Discounts & Payment
    // -------------------------------------------------------------------------
    private static void handleBillingAndSettlement() {
        System.out.println("\n--- Billing, Discounts & Payment Settlement ---");
        int tableNum = readIntInput("Enter Table Number for Bill Generation: ");

        Order order = orderService.getActiveOrder(tableNum);
        if (order == null || order.getItems().isEmpty()) {
            System.out.println("[ERROR] Table #" + tableNum + " has no active order or items to bill!");
            return;
        }

        System.out.println("\nSelect Discount Strategy to Apply:");
        System.out.println("1. Flat Discount (Flat Rs. 50 off on orders >= Rs. 300)");
        System.out.println("2. Percentage Discount (10% off up to Rs. 200)");
        System.out.println("3. Festival Season Special (15% off for Festive orders)");
        System.out.println("4. VIP Membership Discount (15% off for VIP Club Guests)");
        System.out.println("5. No Discount");
        int discChoice = readIntInput("Select discount (1-5): ");

        Discount discount = null;
        switch (discChoice) {
            case 1:
                discount = new FlatDiscount("FLAT50", 50.0, 300.0);
                break;
            case 2:
                discount = new PercentageDiscount("PERC10", 10.0, 200.0);
                break;
            case 3:
                discount = new FestivalDiscount("DIWALI_FEST", 15.0);
                break;
            case 4:
                discount = new MembershipDiscount(order.getCustomer());
                break;
            default:
                discount = null;
        }

        try {
            Bill bill = billingService.generatePreviewBill(tableNum, discount);
            bill.printReceipt();

            System.out.println("Select Payment Mode:");
            for (int i = 0; i < Bill.PAYMENT_METHODS.length; i++) {
                System.out.printf("%d. %s\n", (i + 1), Bill.PAYMENT_METHODS[i]);
            }
            int modeChoice = readIntInput("Choose Payment Mode (1-4): ");
            String payMode = (modeChoice >= 1 && modeChoice <= Bill.PAYMENT_METHODS.length)
                    ? Bill.PAYMENT_METHODS[modeChoice - 1]
                    : "CASH";

            double amountPaid = readDoubleInput("Enter Amount Paid by Customer: Rs. ");

            // Settle Bill with ACID Transaction
            billingService.settleBill(bill, amountPaid, payMode);

            double change = amountPaid - bill.getFinalAmount();
            System.out.println("\n[SUCCESS] Payment Accepted!");
            if (change > 0) {
                System.out.printf("[CHANGE DUE] Please return change to customer: Rs. %.2f\n", change);
            }
            System.out.println("[TABLE STATUS] Table #" + tableNum + " is now FREED and AVAILABLE for new guests.");

        } catch (InsufficientPaymentException e) {
            System.err.println("\n[PAYMENT ERROR] " + e.getMessage());
        } catch (DatabaseOperationException e) {
            System.err.println("\n[TRANSACTION FAILED] " + e.getMessage());
        } catch (Exception e) {
            System.err.println("\n[ERROR] " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // 5. Waiting Queue (FIFO)
    // -------------------------------------------------------------------------
    private static void handleWaitingQueue() {
        System.out.println("\n--- Table Waiting Queue (FIFO Queue) ---");
        System.out.println("1. View Current Waiting List");
        System.out.println("2. Add Customer to Waitlist");
        System.out.println("3. Call Next Customer in Queue");
        int sub = readIntInput("Select an option (1-3): ");

        switch (sub) {
            case 1:
                waitingQueueService.displayWaitlist();
                break;
            case 2:
                System.out.print("Enter Customer Name: ");
                String name = scanner.nextLine().trim();
                System.out.print("Enter Customer Phone: ");
                String phone = scanner.nextLine().trim();
                System.out.print("Is Customer a VIP Member? (y/n): ");
                String isVip = scanner.nextLine().trim();

                Customer c = isVip.equalsIgnoreCase("y") 
                        ? new VIPCustomer(name, phone) 
                        : new RegularCustomer(name, phone);

                waitingQueueService.addCustomerToWaitlist(c);
                break;
            case 3:
                Customer next = waitingQueueService.callNextCustomer();
                if (next != null) {
                    System.out.println("\n[PAGING CUSTOMER] Table ready! Calling: " + next);
                } else {
                    System.out.println("Waiting queue is currently empty.");
                }
                break;
            default:
                System.out.println("Invalid waiting queue option.");
        }
    }

    // -------------------------------------------------------------------------
    // 6. Kitchen Status (Deque & Threads)
    // -------------------------------------------------------------------------
    private static void handleKitchenStatus() {
        System.out.println("\n--- Kitchen Status & Chef Worker Thread ---");
        System.out.println("Chef Worker Thread   : " + chefThread.getName() + " (State: " + chefThread.getState() + ")");
        System.out.println("Pending KOTs in Deque: " + kitchenQueue.getPendingCount());
        System.out.println("VIP Rush tickets are prioritized at the FRONT of the queue.");
    }

    // -------------------------------------------------------------------------
    // 7. Shift Analytics & Audit
    // -------------------------------------------------------------------------
    private static void handleShiftAnalytics() {
        System.out.println("\n--- Shift Reports & Collections Analytics ---");
        billingService.displayAuditSummary();
        tableService.displayFloorPlan();
        orderService.displayOrderedSequence();
    }

    // -------------------------------------------------------------------------
    // Input Helpers
    // -------------------------------------------------------------------------
    private static int readIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("[INPUT ERROR] Please enter a valid integer.");
            }
        }
    }

    private static double readDoubleInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("[INPUT ERROR] Please enter a valid numeric amount.");
            }
        }
    }
}
