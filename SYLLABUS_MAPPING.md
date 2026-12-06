# Chitkara University - Programming in Java Syllabus Mapping

This document provides a line-by-line pedagogical mapping between the **Chitkara University Programming in Java** course syllabus and the **Restaurant Billing and Table Management System** codebase.

---

## 1. Object-Oriented Programming (OOP)

| Syllabus Concept | Description | Project Implementation File(s) & Details |
| :--- | :--- | :--- |
| **Classes & Objects** | Modeling real-world entities with state & behavior | `Table.java`, `MenuItem.java`, `Order.java`, `OrderItem.java`, `Bill.java`, `Customer.java` |
| **Constructors** | Default, parameterized, and overloaded constructors | - `Table()` default and `Table(tableNumber, capacity)`<br>- `Order()` and `Order(tableNumber, customer)`<br>- `MenuItem(name, category, price)` and full parameterized constructors |
| **`this` Keyword** | Instance variable disambiguation & constructor chaining | - Constructor chaining: `this(...)` in `Table.java`, `Order.java`, `MenuItem.java`<br>- Field disambiguation: `this.name = name;` in all models |
| **`static` Keyword** | Class-level state, constants, and counters | - Static counters for ID generation: `orderCounter` in `Order.java`, `billCounter` in `Bill.java`, `customerIdCounter` in `Customer.java`<br>- Static constants: `DEFAULT_GST_RATE = 5.0` in `Billable.java`, `STANDARD_CAPACITIES` in `Table.java`<br>- Static utilities: `DBConnection.getConnection()` in `DBConnection.java` |
| **Inheritance** | Code reuse via parent-child `extends` relationship | - Base class: `Customer.java`<br>- Derived classes: `RegularCustomer.java` and `VIPCustomer.java`<br>- Discount hierarchy: `FlatDiscount`, `PercentageDiscount`, `FestivalDiscount`, `MembershipDiscount` extend `Discount` |
| **Polymorphism** | Dynamic method dispatch and runtime substitution | - `customer.calculateEarnedPoints(billAmount)` behaves differently for `RegularCustomer` (1 pt/100) vs `VIPCustomer` (2 pts/100)<br>- `discount.calculateDiscount(subtotal)` executes the specific subclass algorithm at runtime |
| **Abstraction** | Hiding implementation details using abstract classes | `Discount.java` defines abstract method `public abstract double calculateDiscount(double subtotal);`<br>`Customer.java` defines `public abstract String getCustomerType();` |
| **Interfaces** | Pure contract specification (`implements`) | `Billable.java` interface defines billing methods (`calculateSubtotal()`, `calculateTaxAmount()`, `generateReceipt()`) implemented by `Bill.java`<br>`Comparable<MenuItem>` interface implemented by `MenuItem.java` |

---

## 2. Arrays and Strings

| Syllabus Concept | Description | Project Implementation File(s) & Details |
| :--- | :--- | :--- |
| **Arrays (1D & 2D)** | Fixed-size sequential data structures | - `Table.STANDARD_CAPACITIES`: 1D array of allowed table capacities `{2, 4, 6, 8, 10, 12}`<br>- `Bill.PAYMENT_METHODS`: 1D array of payment channels `{"CASH", "CARD", "UPI", "NET_BANKING"}`<br>- `TableService.java`: 2D arrays for default seating coordinates and floor layout grid display |
| **Strings & Formatting** | String manipulation and formatted reports | - `String.format()`: Formatted receipts, aligned console tables, badges<br>- `StringBuilder`: High-efficiency receipt building in `Bill.generateReceipt()` and reverse traversal in `Order.getItemsInReverseOrder()`<br>- String operations: `trim()`, `toUpperCase()`, `compareToIgnoreCase()`, `substring()` |

---

## 3. Exception Handling

| Syllabus Concept | Description | Project Implementation File(s) & Details |
| :--- | :--- | :--- |
| **try / catch / finally** | Structured runtime error intercept and resource cleanup | - `DBConnection.java`: try-catch-finally for driver loading and connection closing<br>- `BillDAO.java`: try-catch-finally for transaction commit/rollback and statement cleanup<br>- `Main.java`: Input validation try-catch blocks for menu navigation |
| **`throw` and `throws`** | Raising and declaring exception propagation | - Declared with `throws`: Service and DAO methods propagate exceptions up to the presentation layer<br>- Raised with `throw`: Raising business exceptions when constraints fail |
| **Custom Exceptions** | Domain-specific checked exception subclasses | 1. `RestaurantException.java` (base checked exception)<br>2. `TableAlreadyOccupiedException.java`<br>3. `TableNotFoundException.java`<br>4. `MenuItemNotFoundException.java`<br>5. `InvalidOrderException.java`<br>6. `InsufficientPaymentException.java`<br>7. `DatabaseOperationException.java` |

---

## 4. Java Collections Framework

Every collection in the syllabus is implemented in business logic:

| Collection / Contract | Syllabus Role | Project Usage & Location |
| :--- | :--- | :--- |
| **`ArrayList`** | Dynamic resizable array | `Order.java`: Storing order items (`List<OrderItem> items = new ArrayList<>()`)<br>`TableDAO.java`: Storing retrieved database records |
| **`LinkedList`** | Doubly-linked list with fast head/tail insertion | `BillingService.java`: `LinkedList<Bill> auditHistory` storing chronological bills with `addFirst()`<br>`WaitingQueueService.java`: Backing store for waiting customers |
| **`HashSet`** | Unordered set with unique elements (no duplicates) | `MenuService.java`: `Set<String> categories = new HashSet<>()` collecting unique dish categories |
| **`LinkedHashSet`** | Set preserving insertion order | `TableService.java`: `Set<Integer> dailyOccupiedTableSequence = new LinkedHashSet<>()` tracking shift table assignment order |
| **`TreeSet`** | Red-Black Tree sorted set (natural ascending) | `MenuService.java`: `TreeSet<String> sortedItemNames` for alphabetical dish names<br>`TableService.java`: `TreeSet<Integer> distinctCapacities` |
| **`HashMap`** | Key-value mapping with O(1) average lookup | `TableService.java`: `Map<Integer, Table> tableMap`<br>`MenuService.java`: `Map<Integer, MenuItem> menuMap` for instant ID lookup |
| **`LinkedHashMap`** | Key-value map preserving insertion order | `OrderService.java`: `LinkedHashMap<Integer, Integer> orderedItemsSequence` tracking exact chronological order of customer selections |
| **`TreeMap`** | Sorted key-value map (NavigableMap) | `MenuService.java`: `TreeMap<Double, List<MenuItem>> priceGroupedMap` sorting and grouping menu items by price |
| **`Queue`** | FIFO (First-In, First-Out) interface | `WaitingQueueService.java`: `Queue<Customer> waitingQueue = new LinkedList<>()` using `offer()`, `poll()`, `peek()` |
| **`Deque`** | Double-ended queue for priority insertion | `SharedKitchenQueue.java`: `Deque<KitchenOrderTicket> queue = new ArrayDeque<>()` with `addFirst()` for VIP and `addLast()` for regular |
| **`Iterator`** | Safe element-by-element traversal and removal | `Order.java`: `removeItemById(int itemId)` uses `Iterator.remove()` to avoid `ConcurrentModificationException` |
| **`ListIterator`** | Bidirectional list traversal | `Order.java`: `getItemsInReverseOrder()` uses `listIterator(items.size())` and `hasPrevious()` / `previous()` |
| **`Comparable`** | Natural sorting contract (`compareTo`) | `MenuItem.java`: Implements `Comparable<MenuItem>` natural sorting by `itemId` |
| **`Comparator`** | Custom sorting strategy | 1. `MenuItemPriceComparator.java`: Sorts dishes by price asc/desc<br>2. `MenuItemNameComparator.java`: Sorts dishes alphabetically<br>3. `TableCapacityComparator.java`: Sorts tables by seating capacity |

---

## 5. Multi-threading and Synchronization

| Syllabus Concept | Description | Project Implementation File(s) & Details |
| :--- | :--- | :--- |
| **`Thread` Class** | Creating and executing background worker threads | `KitchenOrderProcessor.java extends Thread`: Background chef thread preparing dishes asynchronously |
| **Thread Lifecycle** | `start()`, `run()`, `sleep()`, `interrupt()` | Chef thread starts on system launch, sleeps during dish preparation to simulate cooking, and gracefully interrupts on shutdown |
| **Synchronization** | Preventing race conditions on shared resources | `SharedKitchenQueue.java`: `synchronized addTicket()` and `synchronized takeTicket()` ensure thread-safe queue access |
| **Inter-Thread Communication** | `wait()` and `notifyAll()` | Producer-consumer pattern: Chef thread calls `wait()` when queue is empty; order placement calls `notifyAll()` to wake the chef |

---

## 6. JDBC (Java Database Connectivity)

| Syllabus Concept | Description | Project Implementation File(s) & Details |
| :--- | :--- | :--- |
| **`DriverManager`** | Loading database driver & establishing connections | `DBConnection.java`: `Class.forName("com.mysql.cj.jdbc.Driver")` and `DriverManager.getConnection(...)` |
| **`Connection`** | Session link with MySQL server | `DBConnection.getConnection()`, connection pooling and closing management |
| **`Statement`** | Executing simple static SQL queries | `TableDAO.java`, `MenuItemDAO.java`: Used for schema retrieval and simple queries |
| **`PreparedStatement`** | Parameterized queries preventing SQL injection | Used across `TableDAO`, `MenuItemDAO`, `CustomerDAO`, `OrderDAO`, `BillDAO` |
| **`executeQuery()`** | Executing SQL `SELECT` queries returning `ResultSet` | Reading tables, menu items, active orders, customer profiles |
| **`executeUpdate()`** | Executing SQL `INSERT`, `UPDATE`, `DELETE` (DML) | Adding menu items, changing table occupancy, inserting orders |
| **`ResultSet`** | Navigating relational query rows | Traversal with `while (rs.next())`, data extraction via `getInt()`, `getString()`, `getDouble()`, `getBoolean()`, `getTimestamp()` |
| **ACID Transactions** | Atomic commit & rollback across multiple statements | `BillDAO.settleBillTransaction(Bill bill)`:<br>1. `conn.setAutoCommit(false);`<br>2. Insert bill record<br>3. Update order status to `'BILLED'`<br>4. Free table status to `'AVAILABLE'`<br>5. Update customer loyalty points<br>6. Success: `conn.commit();`<br>7. Failure: `conn.rollback();` in catch block |

---
