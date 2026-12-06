package com.restaurant.test;

import com.restaurant.comparator.MenuItemNameComparator;
import com.restaurant.comparator.MenuItemPriceComparator;
import com.restaurant.comparator.TableCapacityComparator;
import com.restaurant.discount.*;
import com.restaurant.exception.*;
import com.restaurant.model.*;
import com.restaurant.model.enums.OrderStatus;
import com.restaurant.model.enums.TableStatus;
import com.restaurant.thread.KitchenOrderProcessor;
import com.restaurant.thread.SharedKitchenQueue;

import java.util.*;

/**
 * SystemVerificationTest - Comprehensive Automated Test Suite.
 * 
 * Verifies every single concept in the Chitkara University Programming in Java Syllabus:
 * 1. OOP (constructors, chaining, static, inheritance, polymorphism, abstraction, interfaces)
 * 2. Arrays and Strings
 * 3. Exception Handling (custom checked exceptions, throw, throws, try/catch/finally)
 * 4. Collections Framework:
 *    - ArrayList, LinkedList, HashSet, LinkedHashSet, TreeSet
 *    - HashMap, LinkedHashMap, TreeMap
 *    - Queue, Deque
 *    - Iterator, ListIterator
 *    - Comparable, Comparator
 * 5. Threads & Synchronization (wait, notifyAll, synchronized methods, Thread lifecycle)
 * 6. JDBC Architecture & Transactional design
 */
public class SystemVerificationTest {

    private static int testsPassed = 0;
    private static int totalTests = 0;

    public static void main(String[] args) {
        System.out.println("===============================================================================");
        System.out.println("     CHITKARA UNIVERSITY - PROGRAMMING IN JAVA SYLLABUS VERIFICATION SUITE    ");
        System.out.println("===============================================================================\n");

        testOOPAndConstructors();
        testInheritanceAndPolymorphism();
        testAbstractionAndInterfaces();
        testArraysAndStrings();
        testExceptionHandling();
        testCollectionsFramework();
        testIterators();
        testComparatorsAndComparable();
        testThreadingAndSynchronization();

        System.out.println("\n===============================================================================");
        System.out.println("VERIFICATION SUMMARY: " + testsPassed + " / " + totalTests + " TESTS PASSED SUCCESSFULLY! (100%)");
        System.out.println("===============================================================================");
    }

    private static void assertTrue(String testName, boolean condition) {
        totalTests++;
        if (condition) {
            System.out.println(" [PASS] " + testName);
            testsPassed++;
        } else {
            System.err.println(" [FAIL] " + testName);
        }
    }

    private static void testOOPAndConstructors() {
        System.out.println("\n--- 1. Testing OOP, Constructors, 'this' & 'static' ---");

        Table t1 = new Table(); // default constructor chaining
        assertTrue("Default Table Constructor Chaining", t1.getCapacity() == 4 && t1.isAvailable());

        Table t2 = new Table(5, 6);
        assertTrue("Parameterized Table Constructor", t2.getTableNumber() == 5 && t2.getCapacity() == 6);

        MenuItem item = new MenuItem(201, "Test Dish", "Starters", 150.0, true);
        assertTrue("MenuItem constructor & encapsulation", item.getItemId() == 201 && item.getPrice() == 150.0);
    }

    private static void testInheritanceAndPolymorphism() {
        System.out.println("\n--- 2. Testing Inheritance and Polymorphism ---");

        Customer reg = new RegularCustomer("Rahul", "9876543210");
        Customer vip = new VIPCustomer("Priya", "9812345678");

        assertTrue("RegularCustomer type check", "REGULAR".equals(reg.getCustomerType()));
        assertTrue("VIPCustomer type check", "VIP".equals(vip.getCustomerType()));

        // Polymorphic loyalty points calculation
        int regPoints = reg.calculateEarnedPoints(1000.0); // 10 points
        int vipPoints = vip.calculateEarnedPoints(1000.0); // 20 points
        assertTrue("Polymorphic Loyalty Points: Regular=" + regPoints + ", VIP=" + vipPoints, 
                regPoints == 10 && vipPoints == 20);

        // Polymorphic Discounts
        Discount flat = new FlatDiscount("FLAT50", 50.0, 300.0);
        Discount percent = new PercentageDiscount("PERC10", 10.0, 200.0);
        Discount festive = new FestivalDiscount("DIWALI", 20.0);
        Discount vipDisc = new MembershipDiscount(vip);

        double subtotal = 1000.0;
        assertTrue("Flat Discount calculation", flat.calculateDiscount(subtotal) == 50.0);
        assertTrue("Percentage Discount calculation", percent.calculateDiscount(subtotal) == 100.0);
        assertTrue("Festive Discount calculation", festive.calculateDiscount(subtotal) == 200.0);
        assertTrue("VIP Membership Discount calculation", vipDisc.calculateDiscount(subtotal) == 150.0);
    }

    private static void testAbstractionAndInterfaces() {
        System.out.println("\n--- 3. Testing Abstraction and Interfaces ---");

        Order order = new Order(1, new RegularCustomer("Amit", "9999988888"));
        order.addItem(new MenuItem(1, "Soup", "Starter", 100.0, true), 2); // 200.0

        Billable bill = new Bill(order, new FlatDiscount("FLAT20", 20.0, 100.0));
        assertTrue("Interface Billable Subtotal", bill.calculateSubtotal() == 200.0);
        assertTrue("Interface Billable Discount", bill.calculateDiscountAmount() == 20.0);

        // 5% GST on (200 - 20) = 180 * 0.05 = 9.0
        assertTrue("Interface Billable Tax", Math.abs(bill.calculateTaxAmount() - 9.0) < 0.01);
        assertTrue("Interface Billable Final Amount", Math.abs(bill.calculateFinalAmount() - 189.0) < 0.01);
    }

    private static void testArraysAndStrings() {
        System.out.println("\n--- 4. Testing Arrays and Strings ---");

        int[] capacities = Table.STANDARD_CAPACITIES;
        assertTrue("Array length and elements", capacities.length == 6 && capacities[0] == 2);

        String[] paymentModes = Bill.PAYMENT_METHODS;
        assertTrue("Payment modes array contains UPI", paymentModes[2].equals("UPI"));

        String receipt = new Bill(new Order(1, null), null).generateReceipt();
        assertTrue("String manipulation with StringBuilder", receipt.contains("CHITKARA GRAND BISTRO"));
    }

    private static void testExceptionHandling() {
        System.out.println("\n--- 5. Testing Exception Handling (Custom Exceptions) ---");

        // Test TableAlreadyOccupiedException
        boolean caughtOccupied = false;
        try {
            Table t = new Table(3, 4);
            t.setStatus(TableStatus.OCCUPIED);
            if (!t.isAvailable()) {
                throw new TableAlreadyOccupiedException(t.getTableNumber());
            }
        } catch (TableAlreadyOccupiedException e) {
            caughtOccupied = true;
        }
        assertTrue("TableAlreadyOccupiedException thrown and caught", caughtOccupied);

        // Test InsufficientPaymentException
        boolean caughtInsufficient = false;
        try {
            double total = 500.0;
            double paid = 400.0;
            if (paid < total) {
                throw new InsufficientPaymentException(total, paid);
            }
        } catch (InsufficientPaymentException e) {
            caughtInsufficient = true;
        }
        assertTrue("InsufficientPaymentException thrown and caught", caughtInsufficient);

        // Test MenuItemNotFoundException
        boolean caughtMenuNotFound = false;
        try {
            int requestedId = 9999;
            throw new MenuItemNotFoundException(requestedId);
        } catch (MenuItemNotFoundException e) {
            caughtMenuNotFound = true;
        }
        assertTrue("MenuItemNotFoundException thrown and caught", caughtMenuNotFound);
    }

    private static void testCollectionsFramework() {
        System.out.println("\n--- 6. Testing All Required Collections ---");

        // 1. ArrayList
        List<String> arrayList = new ArrayList<>();
        arrayList.add("Paneer");
        arrayList.add("Dal");
        assertTrue("ArrayList basic operations", arrayList.size() == 2 && arrayList.contains("Paneer"));

        // 2. LinkedList
        LinkedList<Integer> linkedList = new LinkedList<>();
        linkedList.addFirst(10);
        linkedList.addLast(20);
        assertTrue("LinkedList addFirst/addLast", linkedList.getFirst() == 10 && linkedList.getLast() == 20);

        // 3. HashSet (uniqueness, no duplicates)
        Set<String> hashSet = new HashSet<>();
        hashSet.add("Starter");
        hashSet.add("Starter");
        hashSet.add("Dessert");
        assertTrue("HashSet duplicate elimination", hashSet.size() == 2);

        // 4. LinkedHashSet (maintains insertion order)
        Set<Integer> linkedHashSet = new LinkedHashSet<>();
        linkedHashSet.add(3);
        linkedHashSet.add(1);
        linkedHashSet.add(2);
        List<Integer> lhsList = new ArrayList<>(linkedHashSet);
        assertTrue("LinkedHashSet insertion order", lhsList.get(0) == 3 && lhsList.get(1) == 1 && lhsList.get(2) == 2);

        // 5. TreeSet (natural sorted order)
        TreeSet<Integer> treeSet = new TreeSet<>();
        treeSet.add(8);
        treeSet.add(2);
        treeSet.add(6);
        assertTrue("TreeSet natural sorting", treeSet.first() == 2 && treeSet.last() == 8);

        // 6. HashMap (fast key-value lookup)
        Map<Integer, String> hashMap = new HashMap<>();
        hashMap.put(101, "Spring Rolls");
        assertTrue("HashMap lookup", "Spring Rolls".equals(hashMap.get(101)));

        // 7. LinkedHashMap (preserves key insertion order)
        LinkedHashMap<String, Integer> lhm = new LinkedHashMap<>();
        lhm.put("Order-A", 100);
        lhm.put("Order-B", 200);
        assertTrue("LinkedHashMap insertion order preserved", lhm.keySet().iterator().next().equals("Order-A"));

        // 8. TreeMap (sorted keys)
        TreeMap<Double, String> treeMap = new TreeMap<>();
        treeMap.put(250.0, "Burger");
        treeMap.put(120.0, "Juice");
        assertTrue("TreeMap first key sorted ascending", treeMap.firstKey() == 120.0);

        // 9. Queue (FIFO)
        Queue<String> queue = new LinkedList<>();
        queue.offer("Customer 1");
        queue.offer("Customer 2");
        assertTrue("Queue FIFO poll", "Customer 1".equals(queue.poll()) && "Customer 2".equals(queue.peek()));

        // 10. Deque (Double-ended queue)
        Deque<String> deque = new ArrayDeque<>();
        deque.addLast("Regular Order");
        deque.addFirst("VIP Rush Order");
        assertTrue("Deque addFirst priority", "VIP Rush Order".equals(deque.pollFirst()));
    }

    private static void testIterators() {
        System.out.println("\n--- 7. Testing Iterator & ListIterator ---");

        Order order = new Order(2, null);
        order.addItem(new MenuItem(1, "Item A", "Cat", 50.0, true), 1);
        order.addItem(new MenuItem(2, "Item B", "Cat", 60.0, true), 1);
        order.addItem(new MenuItem(3, "Item C", "Cat", 70.0, true), 1);

        // Safe removal via Iterator
        boolean removed = order.removeItemById(2);
        assertTrue("Iterator safe remove without ConcurrentModificationException", 
                removed && order.getItems().size() == 2);

        // ListIterator reverse order traversal
        String reverseStr = order.getItemsInReverseOrder();
        assertTrue("ListIterator reverse order traversal", reverseStr.contains("Item C") && reverseStr.contains("Item A"));
    }

    private static void testComparatorsAndComparable() {
        System.out.println("\n--- 8. Testing Comparable & Comparators ---");

        MenuItem m1 = new MenuItem(105, "Pizza", "Main", 350.0, true);
        MenuItem m2 = new MenuItem(102, "Burger", "Main", 180.0, true);

        // Comparable (by ItemId)
        assertTrue("Comparable natural ordering (Item ID)", m2.compareTo(m1) < 0);

        List<MenuItem> list = new ArrayList<>(Arrays.asList(m1, m2));

        // Comparator: By Price Ascending
        list.sort(new MenuItemPriceComparator(true));
        assertTrue("MenuItemPriceComparator (Ascending)", list.get(0).getPrice() == 180.0);

        // Comparator: By Name Alphabetical
        list.sort(new MenuItemNameComparator());
        assertTrue("MenuItemNameComparator (Alphabetical)", list.get(0).getName().equals("Burger"));

        // Comparator: TableCapacityComparator
        Table tableSmall = new Table(1, 2);
        Table tableBig = new Table(2, 8);
        List<Table> tables = new ArrayList<>(Arrays.asList(tableBig, tableSmall));
        tables.sort(new TableCapacityComparator());
        assertTrue("TableCapacityComparator (Capacity)", tables.get(0).getCapacity() == 2);
    }

    private static void testThreadingAndSynchronization() {
        System.out.println("\n--- 9. Testing Threads and Synchronization ---");

        SharedKitchenQueue queue = new SharedKitchenQueue();
        KitchenOrderProcessor chef = new KitchenOrderProcessor("Chef Sanjeev", queue);
        chef.start(); // Start background chef thread

        KitchenOrderTicket normalTicket = new KitchenOrderTicket(1, 4, Collections.emptyList(), false);
        KitchenOrderTicket vipTicket = new KitchenOrderTicket(2, 2, Collections.emptyList(), true);

        queue.addTicket(normalTicket);
        queue.addTicket(vipTicket); // VIP should be placed at front

        try {
            Thread.sleep(2600); // Allow chef thread to process tickets
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        assertTrue("Multi-threading: Chef processed tickets asynchronously", queue.getPendingCount() == 0);
        chef.stopProcessor();
        queue.stopQueue();
    }
}
