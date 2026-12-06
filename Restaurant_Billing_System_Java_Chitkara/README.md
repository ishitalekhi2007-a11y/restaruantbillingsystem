# Restaurant Billing and Table Management System

A complete, beginner-friendly, console-based **Restaurant Billing and Table Management System** built using **Core Java** and **MySQL JDBC**. 

This project is strictly designed and mapped according to the **Chitkara University Programming in Java** syllabus, covering Object-Oriented Programming (OOP), Custom Exception Handling, the Java Collections Framework (all 14 required collections, iterators, and sorting contracts), Multi-threading with Synchronization, and MySQL JDBC with atomic ACID transactions (`commit` and `rollback`).

---

## Key Features

1. **Dining Table Allocation & Availability Tracking**:
   - Visual 2D console floor plan grid.
   - Allocate tables to walk-in or VIP customers.
   - Real-time status changes (`AVAILABLE`, `OCCUPIED`, `RESERVED`).
   - Custom sorting of tables by seating capacity using `TableCapacityComparator`.
   - Tracks the exact sequence of tables occupied during the shift using `LinkedHashSet`.

2. **Menu Management & Sorting**:
   - Categorized catalog (Starters, Main Course, Breads, Rice, Desserts, Beverages).
   - Natural sorting by Item ID via `Comparable<MenuItem>`.
   - Custom sorting by price (low-to-high, high-to-low) via `MenuItemPriceComparator`.
   - Custom alphabetical sorting by name via `MenuItemNameComparator`.
   - Grouping dishes by price using `TreeMap`.
   - Distinct categories extracted via `HashSet` and sorted unique dish names via `TreeSet`.

3. **Customer Order Management**:
   - Dynamic order line items stored in an `ArrayList<OrderItem>`.
   - Safe item removal using `Iterator<OrderItem>` to avoid `ConcurrentModificationException`.
   - Reverse-order inspection using `ListIterator<OrderItem>`.
   - Chronological dish order tracking using `LinkedHashMap`.

4. **Multi-threading & Asynchronous Kitchen Order Ticket (KOT)**:
   - Shared thread-safe queue implemented via `Deque<KitchenOrderTicket>`.
   - VIP rush orders prioritized to the front of the queue (`addFirst`), regular orders to the back (`addLast`).
   - Background Chef thread (`KitchenOrderProcessor extends Thread`) using `synchronized`, `wait()`, and `notifyAll()` to simulate cooking asynchronously without blocking the user interface.

5. **Billing, Discounts, Taxes & Payment**:
   - Standard 5% Restaurant GST split equally into 2.5% CGST and 2.5% SGST.
   - Polymorphic discount calculation via abstract base class `Discount`:
     - `FlatDiscount`: Flat rupee discount above minimum order.
     - `PercentageDiscount`: Percentage deduction with a maximum cap.
     - `FestivalDiscount`: Seasonal promotions.
     - `MembershipDiscount`: Exclusive VIP customer discounts.
   - Formatted ASCII receipts rendered using `StringBuilder`.
   - Payment validation throwing `InsufficientPaymentException`.

6. **MySQL JDBC with ACID Transactions**:
   - Uses `DriverManager`, `Connection`, `Statement`, `PreparedStatement`, and `ResultSet`.
   - Critical billing settlement runs inside an atomic transaction:
     ```java
     conn.setAutoCommit(false);
     // 1. Insert into bills
     // 2. Update orders status to 'BILLED'
     // 3. Update tables status to 'AVAILABLE'
     // 4. Update customer loyalty points
     conn.commit(); // On success
     // If any error occurs:
     conn.rollback(); // On failure
     ```
   - Includes graceful in-memory fallback mode so the entire system can be demonstrated even before MySQL is installed or configured!

7. **Customer Waiting List Queue (FIFO)**:
   - Waiting list implemented using `Queue<Customer>` (`LinkedList`).
   - Operations: `offer()`, `poll()`, `peek()`.

8. **Shift Audit & Analytics**:
   - Chronological audit log using `LinkedList<Bill>` with O(1) head insertion (`addFirst`).
   - Total shift revenue calculation.

---

## Project Structure

```
restaurant-billing-system/
├── lib/
│   └── mysql-connector-j-8.4.0.jar        # Official MySQL JDBC Driver
├── src/
│   └── com/
│       └── restaurant/
│           ├── Main.java                  # Console Application Entry Point
│           ├── config/
│           │   └── DBConnection.java      # JDBC DriverManager & Connection Manager
│           ├── model/
│           │   ├── Table.java             # Dining table entity
│           │   ├── MenuItem.java          # Menu item entity (implements Comparable)
│           │   ├── Customer.java          # Customer base class
│           │   ├── RegularCustomer.java   # Regular customer subclass
│           │   ├── VIPCustomer.java       # VIP customer subclass
│           │   ├── Order.java             # Order model with Iterators
│           │   ├── OrderItem.java         # Order line item
│           │   ├── Billable.java          # Billing interface
│           │   ├── Bill.java              # Bill model (implements Billable)
│           │   ├── KitchenOrderTicket.java# KOT ticket model
│           │   └── enums/
│           │       ├── TableStatus.java   # AVAILABLE, OCCUPIED, RESERVED
│           │       ├── OrderStatus.java   # ACTIVE, BILLED, CANCELLED
│           │       └── PaymentStatus.java # PAID, PENDING, FAILED
│           ├── discount/
│           │   ├── Discount.java          # Abstract base class
│           │   ├── FlatDiscount.java      # Flat discount strategy
│           │   ├── PercentageDiscount.java# Percentage discount strategy
│           │   ├── FestivalDiscount.java  # Seasonal promotion strategy
│           │   └── MembershipDiscount.java# VIP membership discount strategy
│           ├── exception/
│           │   ├── RestaurantException.java           # Base checked exception
│           │   ├── TableAlreadyOccupiedException.java # Table collision
│           │   ├── TableNotFoundException.java        # Invalid table
│           │   ├── MenuItemNotFoundException.java     # Invalid item
│           │   ├── InvalidOrderException.java         # Order validation
│           │   ├── InsufficientPaymentException.java  # Tender amount short
│           │   └── DatabaseOperationException.java    # SQL/Transaction failure
│           ├── comparator/
│           │   ├── MenuItemPriceComparator.java       # Sort dishes by price
│           │   ├── MenuItemNameComparator.java        # Sort dishes by name
│           │   └── TableCapacityComparator.java       # Sort tables by capacity
│           ├── dao/
│           │   ├── TableDAO.java          # Table CRUD via JDBC
│           │   ├── MenuItemDAO.java       # Menu item CRUD via JDBC
│           │   ├── CustomerDAO.java       # Customer CRUD via JDBC
│           │   ├── OrderDAO.java          # Order & line item JDBC
│           │   └── BillDAO.java           # ACID Transaction (commit/rollback)
│           ├── service/
│           │   ├── TableService.java      # Table management (HashMap, LinkedHashSet, TreeSet)
│           │   ├── MenuService.java       # Menu management (TreeMap, HashSet, TreeSet)
│           │   ├── OrderService.java      # Order handling (LinkedHashMap, Iterators)
│           │   ├── BillingService.java    # Billing (LinkedList, Discounts, Taxes)
│           │   └── WaitingQueueService.java # Waiting queue (Queue - FIFO)
│           ├── thread/
│           │   ├── SharedKitchenQueue.java# Thread-safe queue (Deque, wait/notifyAll)
│           │   └── KitchenOrderProcessor.java # Background chef Thread
│           └── test/
│               └── SystemVerificationTest.java # Automated test runner (100% pass)
├── database.sql                           # MySQL database creation & seed data
├── db.properties                          # Database configuration file
├── compile.bat                            # Windows build script
├── run.bat                                # Windows run script
├── test.bat                               # Windows automated test script
├── SYLLABUS_MAPPING.md                    # Detailed syllabus concept mapping
└── README.md                              # Project documentation
```

---

## Prerequisites

1. **Java Development Kit (JDK)**: JDK 8 or higher (JDK 17, 21, or 26 recommended). Verify via terminal:
   ```cmd
   javac -version
   java -version
   ```
2. **MySQL Server** (Optional for demo, required for persistent database operations):
   - MySQL 8.x or XAMPP / WAMP with MySQL running on port 3306.

---

## Setup & Database Configuration

### 1. Initialize the MySQL Database
Open **MySQL Command Line Client** or **MySQL Workbench**, and execute the `database.sql` script:
```sql
SOURCE e:/project - 3/database.sql;
```
Or from the command prompt:
```cmd
mysql -u root -p < database.sql
```
This automatically creates the `restaurant_db` database, generates the 6 relational tables (`tables`, `menu_items`, `customers`, `orders`, `order_items`, `bills`), and populates them with initial seed data.

### 2. Configure Database Credentials
Open `db.properties` and verify your MySQL username and password:
```properties
db.url=jdbc:mysql://localhost:3306/restaurant_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.user=root
db.password=root
db.driver=com.mysql.cj.jdbc.Driver
```

> **Note**: If MySQL server is offline or not installed, the application automatically enters **In-Memory Demonstration Mode**, allowing all console features, collections, threads, and unit tests to run seamlessly without crashes!

---

## How to Compile & Run (Windows)

### Option 1: Using Provided Batch Scripts (Double-click or run from CMD)
1. **Compile**:
   ```cmd
   compile.bat
   ```
2. **Run Interactive System**:
   ```cmd
   run.bat
   ```
3. **Run Automated Test Suite**:
   ```cmd
   test.bat
   ```

### Option 2: Using Manual Command Prompt Commands
1. **Compile**:
   ```cmd
   javac -encoding UTF-8 -cp ".;lib/*" -d bin src\com\restaurant\*.java src\com\restaurant\*\*.java src\com\restaurant\*\*\*.java
   ```
2. **Execute Interactive Application**:
   ```cmd
   java -cp "bin;lib/*" com.restaurant.Main
   ```
3. **Execute Syllabus Verification Suite**:
   ```cmd
   java -cp "bin;lib/*" com.restaurant.test.SystemVerificationTest
   ```

---

## Sample Execution Walkthrough

### 1. Restaurant Floor Plan (Table Availability)
```
+-------------------------------------------------------------+
|                   RESTAURANT FLOOR PLAN                     |
+-------------------------------------------------------------+
| Table #1  (2  Seats) : [ AVAILABLE ]                        |
| Table #2  (2  Seats) : [ AVAILABLE ]                        |
| Table #3  (4  Seats) : [ AVAILABLE ]                        |
| Table #4  (4  Seats) : [ AVAILABLE ]                        |
| Table #5  (6  Seats) : [ AVAILABLE ]                        |
| Table #6  (8  Seats) : [ AVAILABLE ]                        |
+-------------------------------------------------------------+
Distinct Seating Capacities (TreeSet) : [2, 4, 6, 8]
Occupancy Sequence Today (LinkedHashSet): []
+-------------------------------------------------------------+
```

### 2. Placing an Order & Chef Background Processing
```
Created Order #501 for Table #3 (Customer: Priya [VIP])
Added Paneer Tikka (Qty: 2) -> Rs. 480.00
Added Dal Makhani (Qty: 1)  -> Rs. 280.00
Added Garlic Naan (Qty: 3)  -> Rs. 180.00

[KITCHEN QUEUE] VIP Rush Order added to FRONT of queue: KOT #1 [RUSH-VIP] Table #3 (Order #501) - 3 items
[CHEF VIKAS KHANNA PREPARING] KOT #1 [RUSH-VIP] Table #3
[CHEF VIKAS KHANNA READY] Food for Table #3 (Ticket #1) is cooked and ready to serve!
```

### 3. Final Formatted Bill Receipt (with Discounts & GST)
```
======================================================
                 CHITKARA GRAND BISTRO                
             Programming in Java Final Project        
======================================================
Bill ID      : #2001     Date: 2026-11-25 02:15:30
Order ID     : #501      Table Number: #3
Customer     : Priya           [VIP]
------------------------------------------------------
Item Name                  Qty       Rate     Amount
------------------------------------------------------
Paneer Tikka                 2     240.00     480.00
Dal Makhani                  1     280.00     280.00
Garlic Naan                  3      60.00     180.00
------------------------------------------------------
Subtotal                                : Rs.     940.00
Discount (MEMBERSHIP_VIP)               : -Rs.    141.00
CGST (2.5%)                             : Rs.      19.98
SGST (2.5%)                             : Rs.      19.98
======================================================
TOTAL PAYABLE AMOUNT                    : Rs.     838.96
======================================================
Payment Mode : UPI             Status: PAID
======================================================
            Thank You! Visit Us Again!                
======================================================
```

### 4. ACID Transaction Logs
```
[TRANSACTION BEGIN] Started billing transaction for Order #501
[LOYALTY] Awarded 16 points to Priya
[TRANSACTION COMMIT] Billing transaction committed successfully for Bill #2001
[TABLE STATUS] Table #3 is now FREED and AVAILABLE for new guests.
```

---

## Automated Verification Suite

Run `test.bat` or select Option 8 from the console menu to run all automated unit tests covering:
- Constructor chaining (`this(...)`) and default values.
- Inheritance hierarchy (`Customer` -> `RegularCustomer`, `VIPCustomer`).
- Polymorphic dynamic dispatch (`Discount` strategies and loyalty point multipliers).
- Abstraction & `Billable` interface contract.
- Custom checked exception throwing and catching.
- All 14 Collections, Iterators, and Comparators.
- Producer-consumer multi-threading with `wait()`, `notifyAll()`, and `Thread.sleep()`.

**Result**: `100% (23 / 23 Tests Passed)`.
