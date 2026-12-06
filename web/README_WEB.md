# Chitkara Grand Bistro - Web Dashboard & POS System

A modern, responsive, pure frontend **Restaurant Billing & Table Management Dashboard** designed to complement the **Core Java & MySQL backend**.

---

## How to Open & Run the Website

There is **no build step, no npm, and no web server required**! You can run it in two easy ways:

### Option 1: Double-Click Launcher
Double-click `open_website.bat` in the project root folder.

### Option 2: Open Directly in Any Browser
Open `web/index.html` directly in Google Chrome, Microsoft Edge, Firefox, or Safari.

---

## Features & Tab Walkthrough

1. **Dining Tables & Floor Plan (`tab-tables`)**:
   - Visual floor plan cards for Tables #1 to #6 (2, 4, 6, 8 seats).
   - Real-time status indicators (`AVAILABLE` vs `OCCUPIED`).
   - Quick "Allocate Table" dialog to assign tables to walk-in or VIP customers.
   - Quick one-click navigation to Table Order Pad or Bill Settlement.

2. **Order Pad & Menu Catalog (POS) (`tab-pos`)**:
   - **Menu Catalog**: Instant search, category filters (Starters, Main Course, Breads, Rice, Desserts, Beverages), and sorting (Comparable by ID, Comparator by Price asc/desc, Comparator by Name).
   - **Active Order Pad**: Select any table, manage customer profile (Regular vs VIP), add/remove dishes, adjust quantities (`+` / `-`), view line totals.
   - **Polymorphic Discounts**:
     - *Flat ₹50 Off* (orders >= ₹300)
     - *10% Percentage Off* (up to ₹200)
     - *15% Festive Special* (orders >= ₹500)
     - *15% VIP Club Perk* (exclusive for VIP guests)
   - **Taxes**: 5% GST split into 2.5% CGST + 2.5% SGST.
   - **Actions**: "Send KOT to Kitchen" and "Settle Bill & Print".

3. **Kitchen Display System (KDS / KOT) (`tab-kitchen`)**:
   - Live double-ended priority queue (Deque).
   - VIP Rush orders highlighted with flashing red priority tags and placed at the top of the queue.
   - Status transitions: `Cooking in Progress` -> `Ready to Serve` -> `Delivered`.

4. **Customer Waiting Queue (FIFO) (`tab-waitlist`)**:
   - Add waiting guests with party size and VIP status.
   - FIFO queue visualizer with position tags (`#1`, `#2`...).
   - One-click "Seat at Table" automatically finds an available table that fits the party size and initializes their order.

5. **Shift Financial Audit & Reports (`tab-analytics`)**:
   - Real-time KPI summaries: Total Shift Revenue, Settled Bills Count, Discounts Conceded, GST Taxes Collected, Average Order Value.
   - Chronological audit table of all settled bills (LinkedList sequence).
   - "Reprint Receipt" functionality for past bills.

6. **Bill Settlement & Realistic Thermal Receipt Printing**:
   - Simulates the atomic ACID transaction (commit & rollback): frees the table, saves the bill, and awards loyalty points atomically.
   - Payment modes: Cash, UPI, Card, Net Banking.
   - Cash tender input with real-time change calculation and short-payment validation.
   - Dedicated thermal receipt layout with browser printing support (`window.print()`).
