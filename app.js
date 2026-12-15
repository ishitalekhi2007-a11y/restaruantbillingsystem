/**
 * Chitkara Grand Bistro - Frontend POS & Table Management Logic
 * Mirrors the Core Java Object-Oriented Architecture, Collections & Transactions
 */

// =============================================================================
// 1. DATA MODELS & INITIAL STATE
// =============================================================================

const DEFAULT_MENU_ITEMS = [
    { itemId: 101, name: "Paneer Tikka", category: "Starter", price: 240.00, isAvailable: true, icon: "🧀" },
    { itemId: 102, name: "Crispy Corn", category: "Starter", price: 180.00, isAvailable: true, icon: "🌽" },
    { itemId: 103, name: "Chicken Wings", category: "Starter", price: 290.00, isAvailable: true, icon: "🍗" },
    { itemId: 104, name: "Dal Makhani", category: "Main Course", price: 280.00, isAvailable: true, icon: "🍲" },
    { itemId: 105, name: "Butter Paneer Masala", category: "Main Course", price: 320.00, isAvailable: true, icon: "🥘" },
    { itemId: 106, name: "Kadhai Chicken", category: "Main Course", price: 380.00, isAvailable: true, icon: "🍛" },
    { itemId: 107, name: "Garlic Naan", category: "Breads", price: 60.00, isAvailable: true, icon: "🫓" },
    { itemId: 108, name: "Tandoori Roti", category: "Breads", price: 30.00, isAvailable: true, icon: "🫓" },
    { itemId: 109, name: "Jeera Rice", category: "Rice", price: 160.00, isAvailable: true, icon: "🍚" },
    { itemId: 110, name: "Gulab Jamun (2 pcs)", category: "Dessert", price: 90.00, isAvailable: true, icon: "🍯" },
    { itemId: 111, name: "Brownie with Ice Cream", category: "Dessert", price: 180.00, isAvailable: true, icon: "🍨" },
    { itemId: 112, name: "Fresh Lime Soda", category: "Beverage", price: 80.00, isAvailable: true, icon: "🍋" },
    { itemId: 113, name: "Cold Coffee", category: "Beverage", price: 120.00, isAvailable: true, icon: "☕" },
    { itemId: 114, name: "Masala Chai", category: "Beverage", price: 40.00, isAvailable: true, icon: "🍵" }
];

const DEFAULT_TABLES = [
    { tableId: 1, tableNumber: 1, capacity: 2, status: "AVAILABLE" },
    { tableId: 2, tableNumber: 2, capacity: 2, status: "AVAILABLE" },
    { tableId: 3, tableNumber: 3, capacity: 4, status: "OCCUPIED" },
    { tableId: 4, tableNumber: 4, capacity: 4, status: "AVAILABLE" },
    { tableId: 5, tableNumber: 5, capacity: 6, status: "AVAILABLE" },
    { tableId: 6, tableNumber: 6, capacity: 8, status: "AVAILABLE" }
];

const DEFAULT_ORDERS = {
    3: {
        orderId: 501,
        tableNumber: 3,
        customer: {
            customerId: 1001,
            name: "Rahul Sharma",
            phone: "9876543210",
            customerType: "VIP",
            loyaltyPoints: 120
        },
        items: [
            { menuItem: DEFAULT_MENU_ITEMS[0], quantity: 2 }, // Paneer Tikka x 2
            { menuItem: DEFAULT_MENU_ITEMS[3], quantity: 1 }  // Dal Makhani x 1
        ],
        discountCode: "VIP15",
        status: "ACTIVE",
        createdAt: new Date().toISOString()
    }
};

const DEFAULT_KOT_QUEUE = [
    {
        ticketId: 1,
        orderId: 501,
        tableNumber: 3,
        isVIPRush: true,
        items: [
            { name: "Paneer Tikka", quantity: 2 },
            { name: "Dal Makhani", quantity: 1 }
        ],
        status: "COOKING",
        createdAt: new Date().toLocaleTimeString()
    }
];

const DEFAULT_WAITLIST = [
    {
        name: "Diya Patel",
        phone: "9812345678",
        partySize: 2,
        isVIP: false,
        enqueuedAt: new Date().toLocaleTimeString()
    }
];

// App State
let state = {
    tables: JSON.parse(localStorage.getItem("bistro_tables")) || DEFAULT_TABLES,
    menu: DEFAULT_MENU_ITEMS,
    orders: JSON.parse(localStorage.getItem("bistro_orders")) || DEFAULT_ORDERS,
    kitchenQueue: JSON.parse(localStorage.getItem("bistro_kot")) || DEFAULT_KOT_QUEUE,
    waitlist: JSON.parse(localStorage.getItem("bistro_waitlist")) || DEFAULT_WAITLIST,
    auditHistory: JSON.parse(localStorage.getItem("bistro_audit")) || [],
    selectedTableNumber: 3,
    activeCategory: "ALL",
    menuSearchQuery: "",
    menuSortMode: "id"
};

let nextOrderId = 502;
let nextBillId = 2001;
let nextTicketId = 2;
let nextCustomerId = 1002;

// Save State Helper
function persistState() {
    localStorage.setItem("bistro_tables", JSON.stringify(state.tables));
    localStorage.setItem("bistro_orders", JSON.stringify(state.orders));
    localStorage.setItem("bistro_kot", JSON.stringify(state.kitchenQueue));
    localStorage.setItem("bistro_waitlist", JSON.stringify(state.waitlist));
    localStorage.setItem("bistro_audit", JSON.stringify(state.auditHistory));
}

// =============================================================================
// 2. FINANCIAL & DISCOUNT CALCULATIONS (Polymorphism)
// =============================================================================

const GST_RATE = 5.0; // 5% total (2.5% CGST + 2.5% SGST)

/**
 * Polymorphic Discount Strategies mirroring Java Discount subclasses
 */
function calculateDiscount(discountCode, subtotal, customer) {
    if (subtotal <= 0) return 0;

    switch (discountCode) {
        case "FLAT50": // FlatDiscount: Flat Rs. 50 off on orders >= Rs. 300
            return (subtotal >= 300) ? Math.min(50.0, subtotal) : 0;

        case "PERC10": // PercentageDiscount: 10% off capped at Rs. 200
            return Math.min(subtotal * 0.10, 200.0);

        case "FESTIVE15": // FestivalDiscount: 15% Festive season special (min 500)
            return (subtotal >= 500) ? (subtotal * 0.15) : 0;

        case "VIP15": // MembershipDiscount: 15% VIP Club Perk
            if (customer && customer.customerType === "VIP") {
                return subtotal * 0.15;
            }
            return 0;

        default:
            return 0;
    }
}

function calculateOrderTotals(order) {
    if (!order || !order.items || order.items.length === 0) {
        return { subtotal: 0, discountAmount: 0, taxAmount: 0, finalAmount: 0, cgst: 0, sgst: 0 };
    }

    const subtotal = order.items.reduce((sum, item) => sum + (item.menuItem.price * item.quantity), 0);
    const discountCode = order.discountCode || "NONE";
    const discountAmount = calculateDiscount(discountCode, subtotal, order.customer);
    const taxableAmount = Math.max(0, subtotal - discountAmount);
    const taxAmount = taxableAmount * (GST_RATE / 100.0);
    const finalAmount = taxableAmount + taxAmount;

    return {
        subtotal,
        discountAmount,
        taxAmount,
        finalAmount,
        cgst: taxAmount / 2.0,
        sgst: taxAmount / 2.0
    };
}

// =============================================================================
// 3. UI RENDERING ENGINES
// =============================================================================

function showToast(message, type = "info") {
    const container = document.getElementById("toast-container");
    const toast = document.createElement("div");
    toast.className = `toast ${type}`;
    
    let icon = "ℹ️";
    if (type === "success") icon = "✅";
    if (type === "error") icon = "❌";

    toast.innerHTML = `<span>${icon}</span><span>${message}</span>`;
    container.appendChild(toast);

    setTimeout(() => {
        toast.style.opacity = "0";
        setTimeout(() => toast.remove(), 300);
    }, 3200);
}

// Update Top KPI Chips
function renderHeaderKPIs() {
    const availTables = state.tables.filter(t => t.status === "AVAILABLE").length;
    document.getElementById("stat-tables-avail").textContent = `${availTables} / ${state.tables.length}`;
    document.getElementById("stat-tables-avail").className = `metric-value ${availTables > 0 ? 'text-success' : 'text-danger'}`;

    const activeOrderCount = Object.keys(state.orders).length;
    document.getElementById("stat-active-orders").textContent = activeOrderCount;

    const totalRev = state.auditHistory.reduce((sum, b) => sum + b.finalAmount, 0);
    document.getElementById("stat-shift-revenue").textContent = `₹${totalRev.toFixed(2)}`;

    const pendingKOT = state.kitchenQueue.filter(k => k.status !== "DELIVERED").length;
    document.getElementById("stat-kitchen-queue").textContent = `${pendingKOT} KOT`;

    document.getElementById("nav-kot-badge").textContent = pendingKOT;
    document.getElementById("nav-waitlist-badge").textContent = state.waitlist.length;
}

// Render Table Floor Plan
function renderTables(filter = "all") {
    const container = document.getElementById("tables-container");
    container.innerHTML = "";

    const filtered = state.tables.filter(t => {
        if (filter === "all") return true;
        return t.status === filter;
    });

    filtered.forEach(table => {
        const card = document.createElement("div");
        card.className = `table-card ${table.status.toLowerCase()}`;

        const isOccupied = (table.status === "OCCUPIED");
        const activeOrder = state.orders[table.tableNumber];
        const guestName = (activeOrder && activeOrder.customer) ? activeOrder.customer.name : "Unassigned";
        const orderTotals = activeOrder ? calculateOrderTotals(activeOrder) : null;

        card.innerHTML = `
            <div class="table-card-top">
                <div class="table-number-box">
                    <span class="table-badge-num">#${table.tableNumber}</span>
                    <span class="table-capacity">👥 ${table.capacity} Seats</span>
                </div>
                <span class="table-status-pill ${table.status.toLowerCase()}">${table.status}</span>
            </div>

            <div class="table-guest-info">
                <div class="table-guest-name">
                    <span>${guestName}</span>
                    ${activeOrder && activeOrder.customer && activeOrder.customer.customerType === 'VIP' ? '<span class="vip-badge">VIP</span>' : ''}
                </div>
                ${isOccupied && orderTotals ? `<div class="table-active-bill">Bill: ₹${orderTotals.finalAmount.toFixed(2)} (${activeOrder.items.length} items)</div>` : '<div class="text-muted text-sm">Ready for guests</div>'}
            </div>

            <div class="table-card-actions">
                ${isOccupied ? `
                    <button class="btn btn-primary btn-sm btn-block" onclick="selectAndOpenPOS(${table.tableNumber})">
                        📝 Order Pad
                    </button>
                    <button class="btn btn-success btn-sm btn-block" onclick="openSettleBillModal(${table.tableNumber})">
                        💳 Settle
                    </button>
                ` : `
                    <button class="btn btn-secondary btn-sm btn-block" onclick="openAllocateModalForTable(${table.tableNumber})">
                        + Assign Table
                    </button>
                `}
            </div>
        `;
        container.appendChild(card);
    });
}

// Render Menu Grid in POS
function renderMenuGrid() {
    const container = document.getElementById("menu-grid-container");
    container.innerHTML = "";

    let items = [...state.menu];

    // Category Filter
    if (state.activeCategory !== "ALL") {
        items = items.filter(i => i.category.toLowerCase() === state.activeCategory.toLowerCase());
    }

    // Search Filter
    if (state.menuSearchQuery.trim()) {
        const q = state.menuSearchQuery.toLowerCase();
        items = items.filter(i => i.name.toLowerCase().includes(q) || i.category.toLowerCase().includes(q));
    }

    // Sorting (Comparable & Comparator simulation)
    if (state.menuSortMode === "id") {
        items.sort((a, b) => a.itemId - b.itemId); // Comparable (Natural)
    } else if (state.menuSortMode === "price-asc") {
        items.sort((a, b) => a.price - b.price); // Comparator (Price Asc)
    } else if (state.menuSortMode === "price-desc") {
        items.sort((a, b) => b.price - a.price); // Comparator (Price Desc)
    } else if (state.menuSortMode === "name") {
        items.sort((a, b) => a.name.localeCompare(b.name)); // Comparator (Name)
    }

    if (items.length === 0) {
        container.innerHTML = `<div class="col-span-full text-center py-8 text-muted">No dishes matched your criteria.</div>`;
        return;
    }

    items.forEach(item => {
        const card = document.createElement("div");
        card.className = "menu-card";
        card.onclick = () => addItemToActiveOrder(item.itemId);

        card.innerHTML = `
            <div class="menu-card-top">
                <span class="menu-card-cat">${item.category}</span>
                <h4 class="menu-card-name">${item.icon || '🍽️'} ${item.name}</h4>
            </div>
            <div class="menu-card-bottom">
                <span class="menu-card-price">₹${item.price.toFixed(2)}</span>
                <button class="btn-add-item" title="Add to table order" onclick="event.stopPropagation(); addItemToActiveOrder(${item.itemId})">+</button>
            </div>
        `;
        container.appendChild(card);
    });
}

// Render POS Table Selector Options
function updateTableSelectDropdown() {
    const select = document.getElementById("order-table-select");
    select.innerHTML = "";

    state.tables.forEach(t => {
        const opt = document.createElement("option");
        opt.value = t.tableNumber;
        const hasOrder = !!state.orders[t.tableNumber];
        opt.textContent = `Table #${t.tableNumber} (${t.capacity} seats) ${hasOrder ? '• ACTIVE' : '• Empty'}`;
        if (t.tableNumber === state.selectedTableNumber) {
            opt.selected = true;
        }
        select.appendChild(opt);
    });
}

// Render Active Order Panel
function renderActiveOrderPanel() {
    const tableNum = state.selectedTableNumber;
    const order = state.orders[tableNum];
    const tbody = document.getElementById("order-items-tbody");
    const statusDisplay = document.getElementById("order-status-display");
    const btnSendKOT = document.getElementById("btn-send-kot");
    const btnSettle = document.getElementById("btn-proceed-billing");

    if (!order) {
        statusDisplay.textContent = "TABLE EMPTY";
        statusDisplay.className = "order-status-badge";
        document.getElementById("order-cust-name").textContent = "No Customer";
        document.getElementById("order-cust-phone").textContent = "None";
        document.getElementById("order-cust-type").textContent = "NONE";
        document.getElementById("order-cust-type").className = "vip-badge regular";
        document.getElementById("order-cust-points").textContent = "0";

        tbody.innerHTML = `
            <tr>
                <td colspan="5" class="empty-order-msg">
                    Table #${tableNum} is currently empty. Allocate table or click any dish to start an order!
                </td>
            </tr>
        `;

        document.getElementById("pos-subtotal").textContent = "₹0.00";
        document.getElementById("pos-discount-amount").textContent = "-₹0.00";
        document.getElementById("pos-tax-amount").textContent = "₹0.00";
        document.getElementById("pos-final-amount").textContent = "₹0.00";

        btnSendKOT.disabled = true;
        btnSettle.disabled = true;
        return;
    }

    // Populate Active Customer
    const cust = order.customer;
    statusDisplay.textContent = `ACTIVE (Order #${order.orderId})`;
    statusDisplay.className = "order-status-badge active";
    document.getElementById("order-cust-name").textContent = cust.name;
    document.getElementById("order-cust-phone").textContent = cust.phone || "Walk-in";
    document.getElementById("order-cust-type").textContent = cust.customerType;
    document.getElementById("order-cust-type").className = `vip-badge ${cust.customerType === 'VIP' ? '' : 'regular'}`;
    document.getElementById("order-cust-points").textContent = cust.loyaltyPoints || 0;

    // Render Items
    tbody.innerHTML = "";
    if (order.items.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="5" class="empty-order-msg">
                    Order created. Click dishes from menu to add items!
                </td>
            </tr>
        `;
        btnSendKOT.disabled = true;
        btnSettle.disabled = true;
    } else {
        btnSendKOT.disabled = false;
        btnSettle.disabled = false;

        order.items.forEach((item, index) => {
            const tr = document.createElement("tr");
            const lineTotal = item.menuItem.price * item.quantity;
            tr.innerHTML = `
                <td>
                    <strong>${item.menuItem.name}</strong>
                </td>
                <td class="text-center">
                    <div class="qty-control">
                        <button class="btn-qty" onclick="changeItemQty(${item.menuItem.itemId}, -1)">-</button>
                        <span>${item.quantity}</span>
                        <button class="btn-qty" onclick="changeItemQty(${item.menuItem.itemId}, 1)">+</button>
                    </div>
                </td>
                <td class="text-right">₹${item.menuItem.price.toFixed(2)}</td>
                <td class="text-right font-mono font-bold">₹${lineTotal.toFixed(2)}</td>
                <td class="text-center">
                    <button class="btn-remove-line" title="Remove line item" onclick="removeOrderItem(${item.menuItem.itemId})">🗑️</button>
                </td>
            `;
            tbody.appendChild(tr);
        });
    }

    // Financial Calculation
    const totals = calculateOrderTotals(order);
    document.getElementById("pos-subtotal").textContent = `₹${totals.subtotal.toFixed(2)}`;
    document.getElementById("pos-discount-amount").textContent = `-₹${totals.discountAmount.toFixed(2)}`;
    document.getElementById("pos-tax-amount").textContent = `₹${totals.taxAmount.toFixed(2)}`;
    document.getElementById("pos-final-amount").textContent = `₹${totals.finalAmount.toFixed(2)}`;

    // Set discount selector value
    document.getElementById("pos-discount-select").value = order.discountCode || "NONE";
}

// Render Kitchen Display System (KDS)
function renderKitchenQueue() {
    const container = document.getElementById("kitchen-tickets-container");
    container.innerHTML = "";

    const activeTickets = state.kitchenQueue.filter(k => k.status !== "DELIVERED");

    if (activeTickets.length === 0) {
        container.innerHTML = `
            <div class="col-span-full text-center py-12 text-muted">
                <h3>🍽️ Kitchen Queue is Empty</h3>
                <p class="text-sm mt-1">All orders have been prepared and served to dining tables.</p>
            </div>
        `;
        return;
    }

    activeTickets.forEach(ticket => {
        const card = document.createElement("div");
        card.className = `kot-card ${ticket.isVIPRush ? 'rush-vip' : ''}`;

        card.innerHTML = `
            <div class="kot-header">
                <div>
                    <span class="kot-title">KOT #${ticket.ticketId} • Table #${ticket.tableNumber}</span>
                    <div class="text-muted text-sm font-mono mt-1">Order #${ticket.orderId} • ${ticket.createdAt}</div>
                </div>
                <span class="kot-priority-badge ${ticket.isVIPRush ? 'vip' : 'badge-primary'}">
                    ${ticket.isVIPRush ? '⚡ VIP RUSH' : 'STANDARD'}
                </span>
            </div>
            <div class="kot-body">
                <ul class="kot-items-list">
                    ${ticket.items.map(i => `
                        <li class="kot-item">
                            <span>${i.name}</span>
                            <strong>x ${i.quantity}</strong>
                        </li>
                    `).join('')}
                </ul>
            </div>
            <div class="kot-footer">
                <span class="badge ${ticket.status === 'READY' ? 'badge-success' : 'badge-warning'}">
                    ${ticket.status === 'READY' ? '🍲 Ready to Serve' : '🔥 Cooking in Progress'}
                </span>
                <div>
                    ${ticket.status === 'COOKING' ? `
                        <button class="btn btn-warning btn-sm" onclick="advanceKOTStatus(${ticket.ticketId}, 'READY')">
                            Mark Ready
                        </button>
                    ` : `
                        <button class="btn btn-success btn-sm" onclick="advanceKOTStatus(${ticket.ticketId}, 'DELIVERED')">
                            ✅ Delivered
                        </button>
                    `}
                </div>
            </div>
        `;
        container.appendChild(card);
    });
}

// Render Waiting List Queue (FIFO)
function renderWaitlist() {
    const container = document.getElementById("waitlist-container");
    container.innerHTML = "";

    document.getElementById("waitlist-count-badge").textContent = `${state.waitlist.length} Guests in Line`;

    if (state.waitlist.length === 0) {
        container.innerHTML = `
            <div class="text-center py-8 text-muted">
                No guests waiting in queue. Dining tables are ready!
            </div>
        `;
        return;
    }

    state.waitlist.forEach((entry, idx) => {
        const card = document.createElement("div");
        card.className = "waitlist-item-card";

        card.innerHTML = `
            <div style="display: flex; align-items: center; gap: 0.75rem;">
                <div class="waitlist-pos-badge">#${idx + 1}</div>
                <div>
                    <strong>${entry.name}</strong> ${entry.isVIP ? '<span class="vip-badge">VIP</span>' : ''}
                    <div class="text-muted text-sm">
                        📞 ${entry.phone} • 👥 ${entry.partySize} Guests • Enqueued: ${entry.enqueuedAt}
                    </div>
                </div>
            </div>
            <button class="btn btn-primary btn-sm" onclick="seatWaitlistCustomer(${idx})">
                🪑 Seat at Table
            </button>
        `;
        container.appendChild(card);
    });
}

// Render Shift Audit & Analytics
function renderAnalytics() {
    const tbody = document.getElementById("audit-table-tbody");
    tbody.innerHTML = "";

    const totalRev = state.auditHistory.reduce((s, b) => s + b.finalAmount, 0);
    const totalDisc = state.auditHistory.reduce((s, b) => s + b.discountAmount, 0);
    const totalTax = state.auditHistory.reduce((s, b) => s + b.taxAmount, 0);
    const avgOrder = state.auditHistory.length > 0 ? (totalRev / state.auditHistory.length) : 0;

    document.getElementById("kpi-total-revenue").textContent = `₹${totalRev.toFixed(2)}`;
    document.getElementById("kpi-bills-count").textContent = `${state.auditHistory.length} bills settled`;
    document.getElementById("kpi-discounts-given").textContent = `₹${totalDisc.toFixed(2)}`;
    document.getElementById("kpi-taxes-collected").textContent = `₹${totalTax.toFixed(2)}`;
    document.getElementById("kpi-avg-order").textContent = `₹${avgOrder.toFixed(2)}`;

    if (state.auditHistory.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="11" class="text-center text-muted py-4">
                    No bills settled yet in this shift.
                </td>
            </tr>
        `;
        return;
    }

    state.auditHistory.forEach(bill => {
        const tr = document.createElement("tr");
        tr.innerHTML = `
            <td><strong>#${bill.billId}</strong></td>
            <td>#${bill.orderId}</td>
            <td>Table #${bill.tableNumber}</td>
            <td>${bill.customerName} <span class="text-sm text-muted">[${bill.customerType}]</span></td>
            <td>₹${bill.subtotal.toFixed(2)}</td>
            <td class="text-success">-₹${bill.discountAmount.toFixed(2)}</td>
            <td>₹${bill.taxAmount.toFixed(2)}</td>
            <td class="font-mono font-bold text-accent">₹${bill.finalAmount.toFixed(2)}</td>
            <td><span class="badge badge-info">${bill.paymentMethod}</span></td>
            <td class="text-sm text-muted">${new Date(bill.timestamp).toLocaleTimeString()}</td>
            <td class="text-center">
                <button class="btn btn-secondary btn-sm" onclick="reprintBillModal(${bill.billId})">
                    🖨️ Receipt
                </button>
            </td>
        `;
        tbody.appendChild(tr);
    });
}

// Master Refresh
function refreshAllViews() {
    renderHeaderKPIs();
    renderTables();
    renderMenuGrid();
    updateTableSelectDropdown();
    renderActiveOrderPanel();
    renderKitchenQueue();
    renderWaitlist();
    renderAnalytics();
    persistState();
}

// =============================================================================
// 4. POS BUSINESS LOGIC & ORDER OPERATIONS
// =============================================================================

function selectAndOpenPOS(tableNumber) {
    state.selectedTableNumber = tableNumber;
    switchTab("tab-pos");
    refreshAllViews();
}

function addItemToActiveOrder(itemId) {
    const tableNum = state.selectedTableNumber;
    const table = state.tables.find(t => t.tableNumber === tableNum);
    const menuItem = state.menu.find(m => m.itemId === itemId);

    if (!menuItem || !menuItem.isAvailable) {
        showToast("Item is currently out of stock!", "error");
        return;
    }

    // If table doesn't have an order yet, automatically allocate it
    if (!state.orders[tableNum]) {
        table.status = "OCCUPIED";
        state.orders[tableNum] = {
            orderId: nextOrderId++,
            tableNumber: tableNum,
            customer: {
                customerId: nextCustomerId++,
                name: "Walk-in Guest",
                phone: "0000000000",
                customerType: "REGULAR",
                loyaltyPoints: 0
            },
            items: [],
            discountCode: "NONE",
            status: "ACTIVE",
            createdAt: new Date().toISOString()
        };
        showToast(`Auto-allocated Table #${tableNum} for order`, "info");
    }

    const order = state.orders[tableNum];
    const existing = order.items.find(i => i.menuItem.itemId === itemId);

    if (existing) {
        existing.quantity += 1;
    } else {
        order.items.push({ menuItem, quantity: 1 });
    }

    showToast(`Added ${menuItem.name} to Table #${tableNum}`, "success");
    refreshAllViews();
}

function changeItemQty(itemId, delta) {
    const order = state.orders[state.selectedTableNumber];
    if (!order) return;

    const item = order.items.find(i => i.menuItem.itemId === itemId);
    if (!item) return;

    item.quantity += delta;
    if (item.quantity <= 0) {
        removeOrderItem(itemId);
        return;
    }

    refreshAllViews();
}

function removeOrderItem(itemId) {
    const order = state.orders[state.selectedTableNumber];
    if (!order) return;

    // Mirrors Iterator safe remove
    order.items = order.items.filter(i => i.menuItem.itemId !== itemId);
    showToast("Item removed from order", "info");
    refreshAllViews();
}

// Send KOT to Kitchen Queue (mirrors Deque priority)
function sendCurrentOrderKOT() {
    const order = state.orders[state.selectedTableNumber];
    if (!order || order.items.length === 0) {
        showToast("No items in order to send to kitchen!", "error");
        return;
    }

    const isVIP = (order.customer && order.customer.customerType === "VIP");
    const kotTicket = {
        ticketId: nextTicketId++,
        orderId: order.orderId,
        tableNumber: order.tableNumber,
        isVIPRush: isVIP,
        items: order.items.map(i => ({ name: i.menuItem.name, quantity: i.quantity })),
        status: "COOKING",
        createdAt: new Date().toLocaleTimeString()
    };

    if (isVIP) {
        state.kitchenQueue.unshift(kotTicket); // VIP priority: addFirst to Deque
        showToast(`⚡ VIP Rush KOT #${kotTicket.ticketId} prioritized at FRONT of Kitchen queue!`, "success");
    } else {
        state.kitchenQueue.push(kotTicket); // Standard: addLast to Deque
        showToast(`KOT #${kotTicket.ticketId} routed to Kitchen Chef`, "info");
    }

    refreshAllViews();
}

function advanceKOTStatus(ticketId, newStatus) {
    const ticket = state.kitchenQueue.find(k => k.ticketId === ticketId);
    if (!ticket) return;

    ticket.status = newStatus;
    if (newStatus === "DELIVERED") {
        showToast(`Table #${ticket.tableNumber} food delivered!`, "success");
    } else {
        showToast(`KOT #${ticketId} is cooked and ready to serve!`, "info");
    }
    refreshAllViews();
}

// =============================================================================
// 5. BILLING SETTLEMENT MODAL & THERMAL RECEIPT
// =============================================================================

let activeSettlingBill = null;

function openSettleBillModal(tableNumber) {
    const order = state.orders[tableNumber];
    if (!order || order.items.length === 0) {
        showToast(`Table #${tableNumber} has no items to bill!`, "error");
        return;
    }

    const totals = calculateOrderTotals(order);
    activeSettlingBill = {
        billId: nextBillId++,
        orderId: order.orderId,
        tableNumber: order.tableNumber,
        customerName: order.customer.name,
        customerType: order.customer.customerType,
        items: [...order.items],
        subtotal: totals.subtotal,
        discountCode: order.discountCode || "NONE",
        discountAmount: totals.discountAmount,
        cgst: totals.cgst,
        sgst: totals.sgst,
        taxAmount: totals.taxAmount,
        finalAmount: totals.finalAmount,
        paymentMethod: "CASH",
        timestamp: new Date().toISOString()
    };

    populateReceiptPreview(activeSettlingBill);

    // Reset settlement inputs
    document.getElementById("settle-tendered-amount").value = Math.ceil(totals.finalAmount);
    updateChangeCalculation();

    document.getElementById("modal-settle-bill").classList.add("active");
}

function populateReceiptPreview(bill) {
    document.getElementById("rec-bill-id").textContent = `#${bill.billId}`;
    document.getElementById("rec-date").textContent = new Date(bill.timestamp).toLocaleString();
    document.getElementById("rec-table-num").textContent = `Table #${bill.tableNumber}`;
    document.getElementById("rec-cust-name").textContent = bill.customerName;
    document.getElementById("rec-cust-type").textContent = `[${bill.customerType}]`;

    const tbody = document.getElementById("rec-items-tbody");
    tbody.innerHTML = "";
    bill.items.forEach(item => {
        const tr = document.createElement("tr");
        const lineAmt = item.menuItem.price * item.quantity;
        tr.innerHTML = `
            <td>${item.menuItem.name}</td>
            <td class="text-center">${item.quantity}</td>
            <td class="text-right">₹${item.menuItem.price.toFixed(2)}</td>
            <td class="text-right">₹${lineAmt.toFixed(2)}</td>
        `;
        tbody.appendChild(tr);
    });

    document.getElementById("rec-subtotal").textContent = `₹${bill.subtotal.toFixed(2)}`;
    document.getElementById("rec-discount").textContent = `-₹${bill.discountAmount.toFixed(2)}`;
    document.getElementById("rec-cgst").textContent = `₹${bill.cgst.toFixed(2)}`;
    document.getElementById("rec-sgst").textContent = `₹${bill.sgst.toFixed(2)}`;
    document.getElementById("rec-final-total").textContent = `₹${bill.finalAmount.toFixed(2)}`;
    document.getElementById("rec-payment-mode").textContent = bill.paymentMethod;

    document.getElementById("settle-calc-total").textContent = `₹${bill.finalAmount.toFixed(2)}`;
}

function updateChangeCalculation() {
    if (!activeSettlingBill) return;

    const tenderedInput = document.getElementById("settle-tendered-amount");
    const tendered = parseFloat(tenderedInput.value) || 0;
    const required = activeSettlingBill.finalAmount;

    document.getElementById("settle-calc-tendered").textContent = `₹${tendered.toFixed(2)}`;

    const change = tendered - required;
    const changeValElem = document.getElementById("settle-change-val");
    const changeLabelElem = document.getElementById("settle-change-label");

    if (change < 0) {
        changeLabelElem.textContent = "Amount Short:";
        changeValElem.textContent = `₹${Math.abs(change).toFixed(2)}`;
        changeValElem.className = "text-danger";
    } else {
        changeLabelElem.textContent = "Change to Return:";
        changeValElem.textContent = `₹${change.toFixed(2)}`;
        changeValElem.className = "text-success";
    }
}

// Complete ACID Transaction
function confirmBillSettlement() {
    if (!activeSettlingBill) return;

    const tendered = parseFloat(document.getElementById("settle-tendered-amount").value) || 0;
    if (tendered < activeSettlingBill.finalAmount) {
        showToast(`Insufficient payment! Required: ₹${activeSettlingBill.finalAmount.toFixed(2)}`, "error");
        return;
    }

    // Step 1: Add to audit log (LinkedList unshift/addFirst)
    state.auditHistory.unshift(activeSettlingBill);

    // Step 2: Free table (status = AVAILABLE)
    const table = state.tables.find(t => t.tableNumber === activeSettlingBill.tableNumber);
    if (table) {
        table.status = "AVAILABLE";
    }

    // Step 3: Remove active order
    delete state.orders[activeSettlingBill.tableNumber];

    // Close Modal
    document.getElementById("modal-settle-bill").classList.remove("active");

    showToast(`✅ Bill #${activeSettlingBill.billId} settled! Table #${activeSettlingBill.tableNumber} is now FREE.`, "success");
    activeSettlingBill = null;

    refreshAllViews();
}

function reprintBillModal(billId) {
    const bill = state.auditHistory.find(b => b.billId === billId);
    if (!bill) return;

    populateReceiptPreview(bill);
    document.getElementById("settle-tendered-amount").value = bill.finalAmount;
    updateChangeCalculation();
    document.getElementById("modal-settle-bill").classList.add("active");
}

// =============================================================================
// 6. TABLE ALLOCATION & WAITING LIST
// =============================================================================

function openAllocateModalForTable(tableNumber) {
    const select = document.getElementById("modal-alloc-table-select");
    select.innerHTML = "";

    const available = state.tables.filter(t => t.status === "AVAILABLE");
    if (available.length === 0) {
        showToast("No tables available to allocate!", "error");
        return;
    }

    available.forEach(t => {
        const opt = document.createElement("option");
        opt.value = t.tableNumber;
        opt.textContent = `Table #${t.tableNumber} (${t.capacity} Seats)`;
        if (t.tableNumber === tableNumber) opt.selected = true;
        select.appendChild(opt);
    });

    document.getElementById("modal-alloc-cust-name").value = "";
    document.getElementById("modal-alloc-cust-phone").value = "";
    document.getElementById("modal-alloc-is-vip").checked = false;

    document.getElementById("modal-allocate").classList.add("active");
}

function handleTableAllocationSubmit(e) {
    e.preventDefault();
    const tableNum = parseInt(document.getElementById("modal-alloc-table-select").value);
    const name = document.getElementById("modal-alloc-cust-name").value.trim();
    const phone = document.getElementById("modal-alloc-cust-phone").value.trim();
    const isVip = document.getElementById("modal-alloc-is-vip").checked;

    const table = state.tables.find(t => t.tableNumber === tableNum);
    if (!table) return;

    table.status = "OCCUPIED";
    state.orders[tableNum] = {
        orderId: nextOrderId++,
        tableNumber: tableNum,
        customer: {
            customerId: nextCustomerId++,
            name: name || "Guest",
            phone: phone || "0000000000",
            customerType: isVip ? "VIP" : "REGULAR",
            loyaltyPoints: isVip ? 100 : 0
        },
        items: [],
        discountCode: isVip ? "VIP15" : "NONE",
        status: "ACTIVE",
        createdAt: new Date().toISOString()
    };

    document.getElementById("modal-allocate").classList.remove("active");
    showToast(`Table #${tableNum} allocated to ${name}`, "success");
    selectAndOpenPOS(tableNum);
}

// Seat from Waitlist
function seatWaitlistCustomer(index) {
    const customer = state.waitlist[index];
    if (!customer) return;

    // Find first available table that fits party size
    const matchingTable = state.tables.find(t => t.status === "AVAILABLE" && t.capacity >= customer.partySize);
    if (!matchingTable) {
        showToast(`No available table with capacity >= ${customer.partySize} seats right now!`, "error");
        return;
    }

    // Allocate
    matchingTable.status = "OCCUPIED";
    state.orders[matchingTable.tableNumber] = {
        orderId: nextOrderId++,
        tableNumber: matchingTable.tableNumber,
        customer: {
            customerId: nextCustomerId++,
            name: customer.name,
            phone: customer.phone,
            customerType: customer.isVIP ? "VIP" : "REGULAR",
            loyaltyPoints: customer.isVIP ? 100 : 0
        },
        items: [],
        discountCode: customer.isVIP ? "VIP15" : "NONE",
        status: "ACTIVE",
        createdAt: new Date().toISOString()
    };

    // Remove from waitlist (Queue poll)
    state.waitlist.splice(index, 1);

    showToast(`Seated ${customer.name} at Table #${matchingTable.tableNumber}!`, "success");
    selectAndOpenPOS(matchingTable.tableNumber);
}

// =============================================================================
// 7. EVENT LISTENERS & SETUP
// =============================================================================

function switchTab(targetTabId) {
    document.querySelectorAll(".nav-tab").forEach(tab => {
        tab.classList.toggle("active", tab.dataset.tab === targetTabId);
    });

    document.querySelectorAll(".tab-pane").forEach(pane => {
        pane.classList.toggle("active", pane.id === targetTabId);
    });
}

document.addEventListener("DOMContentLoaded", () => {
    // Nav Tabs
    document.querySelectorAll(".nav-tab").forEach(tab => {
        tab.addEventListener("click", () => switchTab(tab.dataset.tab));
    });

    // Table Filters
    document.querySelectorAll(".btn-filter").forEach(btn => {
        btn.addEventListener("click", (e) => {
            document.querySelectorAll(".btn-filter").forEach(b => b.classList.remove("active"));
            e.target.classList.add("active");
            renderTables(e.target.dataset.filter);
        });
    });

    // Menu Category Pills
    document.querySelectorAll(".cat-pill").forEach(pill => {
        pill.addEventListener("click", (e) => {
            document.querySelectorAll(".cat-pill").forEach(p => p.classList.remove("active"));
            e.target.classList.add("active");
            state.activeCategory = e.target.dataset.category;
            renderMenuGrid();
        });
    });

    // Menu Search & Sort
    document.getElementById("menu-search-input").addEventListener("input", (e) => {
        state.menuSearchQuery = e.target.value;
        renderMenuGrid();
    });

    document.getElementById("menu-sort-select").addEventListener("change", (e) => {
        state.menuSortMode = e.target.value;
        renderMenuGrid();
    });

    // POS Table Switcher
    document.getElementById("order-table-select").addEventListener("change", (e) => {
        state.selectedTableNumber = parseInt(e.target.value);
        renderActiveOrderPanel();
    });

    // Discount Selector
    document.getElementById("pos-discount-select").addEventListener("change", (e) => {
        const order = state.orders[state.selectedTableNumber];
        if (order) {
            order.discountCode = e.target.value;
            renderActiveOrderPanel();
            persistState();
        }
    });

    // Action Buttons
    document.getElementById("btn-send-kot").addEventListener("click", sendCurrentOrderKOT);
    document.getElementById("btn-proceed-billing").addEventListener("click", () => {
        openSettleBillModal(state.selectedTableNumber);
    });

    // Table Allocation
    document.getElementById("btn-open-allocate-modal").addEventListener("click", () => {
        openAllocateModalForTable(1);
    });
    document.getElementById("allocate-table-form").addEventListener("submit", handleTableAllocationSubmit);

    // Bill Settlement Controls
    document.querySelectorAll("input[name='pay-method']").forEach(radio => {
        radio.addEventListener("change", (e) => {
            document.querySelectorAll(".pay-radio").forEach(r => r.classList.remove("active"));
            e.target.closest(".pay-radio").classList.add("active");
            if (activeSettlingBill) {
                activeSettlingBill.paymentMethod = e.target.value;
                document.getElementById("rec-payment-mode").textContent = e.target.value;
            }
        });
    });

    document.getElementById("settle-tendered-amount").addEventListener("input", updateChangeCalculation);
    document.getElementById("btn-confirm-settlement").addEventListener("click", confirmBillSettlement);
    document.getElementById("btn-print-receipt").addEventListener("click", () => window.print());

    // Waitlist Form
    document.getElementById("waitlist-form").addEventListener("submit", (e) => {
        e.preventDefault();
        const name = document.getElementById("wl-name").value.trim();
        const phone = document.getElementById("wl-phone").value.trim();
        const size = parseInt(document.getElementById("wl-size").value) || 2;
        const isVIP = document.getElementById("wl-is-vip").checked;

        state.waitlist.push({
            name,
            phone,
            partySize: size,
            isVIP,
            enqueuedAt: new Date().toLocaleTimeString()
        });

        document.getElementById("waitlist-form").reset();
        showToast(`Added ${name} to waiting queue (Position: #${state.waitlist.length})`, "info");
        refreshAllViews();
    });

    // Reset Shift
    document.getElementById("btn-reset-demo").addEventListener("click", () => {
        if (confirm("Reset current shift data to default demo state?")) {
            localStorage.clear();
            state.tables = JSON.parse(JSON.stringify(DEFAULT_TABLES));
            state.orders = JSON.parse(JSON.stringify(DEFAULT_ORDERS));
            state.kitchenQueue = JSON.parse(JSON.stringify(DEFAULT_KOT_QUEUE));
            state.waitlist = JSON.parse(JSON.stringify(DEFAULT_WAITLIST));
            state.auditHistory = [];
            state.selectedTableNumber = 3;
            refreshAllViews();
            showToast("Shift reset to default demo state", "info");
        }
    });

    // Modal Close buttons
    document.querySelectorAll("[data-close]").forEach(btn => {
        btn.addEventListener("click", (e) => {
            const modalId = e.target.dataset.close;
            document.getElementById(modalId).classList.remove("active");
        });
    });

    // Initial Render
    refreshAllViews();
});
// =============================================================================
// STAFF ATTENDANCE (simple feature)
// =============================================================================

const DEFAULT_STAFF = [
    { id: 1, name: "Ravi Kumar",   role: "Chef",    status: "ABSENT", checkIn: "-", checkOut: "-" },
    { id: 2, name: "Anita Singh",  role: "Waiter",  status: "ABSENT", checkIn: "-", checkOut: "-" },
    { id: 3, name: "Mohit Verma",  role: "Cashier", status: "ABSENT", checkIn: "-", checkOut: "-" },
    { id: 4, name: "Sneha Gupta",  role: "Waiter",  status: "ABSENT", checkIn: "-", checkOut: "-" }
];

// Load saved staff from the browser, or use the default list
let staffList = JSON.parse(localStorage.getItem("bistro_staff")) || DEFAULT_STAFF;

function saveStaff() {
    localStorage.setItem("bistro_staff", JSON.stringify(staffList));
}

function currentTime() {
    return new Date().toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" });
}

// Draw the attendance table on the screen
function renderStaff() {
    const body = document.getElementById("staff-table-body");
    if (!body) return;

    body.innerHTML = staffList.map(s => {
        let action = "";
        if (s.status === "ABSENT") {
            action = `<button class="btn btn-success btn-sm" onclick="staffCheckIn(${s.id})">Check In</button>`;
        } else if (s.status === "PRESENT") {
            action = `<button class="btn btn-secondary btn-sm" onclick="staffCheckOut(${s.id})">Check Out</button>`;
        } else {
            action = "Shift done";
        }
        return `<tr>
            <td>${s.name}</td>
            <td>${s.role}</td>
            <td><span class="staff-status ${s.status}">${s.status.replace("_", " ")}</span></td>
            <td>${s.checkIn}</td>
            <td>${s.checkOut}</td>
            <td class="text-center">${action}</td>
        </tr>`;
    }).join("");

    document.getElementById("staff-present-count").textContent = staffList.filter(s => s.status === "PRESENT").length;
    document.getElementById("staff-absent-count").textContent = staffList.filter(s => s.status === "ABSENT").length;
    document.getElementById("staff-out-count").textContent = staffList.filter(s => s.status === "CHECKED_OUT").length;
}

function staffCheckIn(id) {
    const s = staffList.find(x => x.id === id);
    s.status = "PRESENT";
    s.checkIn = currentTime();
    saveStaff();
    renderStaff();
    showToast(`${s.name} checked in at ${s.checkIn}`, "success");
}

function staffCheckOut(id) {
    const s = staffList.find(x => x.id === id);
    s.status = "CHECKED_OUT";
    s.checkOut = currentTime();
    saveStaff();
    renderStaff();
    showToast(`${s.name} checked out at ${s.checkOut}`, "info");
}

function addStaff() {
    const nameInput = document.getElementById("staff-name-input");
    const name = nameInput.value.trim();
    if (name === "") {
        showToast("Please enter the staff name", "error");
        return;
    }
    const role = document.getElementById("staff-role-input").value;
    staffList.push({ id: Date.now(), name: name, role: role, status: "ABSENT", checkIn: "-", checkOut: "-" });
    nameInput.value = "";
    saveStaff();
    renderStaff();
    showToast(`${name} added to staff`, "success");
}

// Connect the button and show the table when the page loads
document.addEventListener("DOMContentLoaded", () => {
    document.getElementById("btn-add-staff").addEventListener("click", addStaff);
    renderStaff();
});