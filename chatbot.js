/**
 * Staff Chatbot - lets restaurant staff ask quick questions
 * like "which tables are free?" and get answers from live data.
 * It only READS the data from app.js (the `state` variable). It changes nothing.
 */

// ---------- 1. Small helper functions ----------
function money(n) {
    return "₹" + n.toFixed(2);
}

// ---------- 2. The "brain": takes the staff's question, returns an answer ----------
function getBotReply(question) {
    const q = question.toLowerCase().trim();

    // ----- Greetings / help -----
    if (q === "" ) return "Please type a question 🙂";
    if (/^(hi|hello|hey|help)\b/.test(q) || q.includes("what can you do")) {
        return "Hi! I'm the Staff Assistant 🤖. You can ask me:\n" +
               "• Which tables are free?\n" +
               "• Which tables are occupied?\n" +
               "• Table 3 status\n" +
               "• Table for 4 people\n" +
               "• Kitchen queue\n" +
               "• Waiting list\n" +
               "• Today's revenue\n" +
               "• Top selling item\n" +
               "• Price of Cold Coffee\n" +
               "• Menu";
    }

    // ----- A specific table: "table 3", "status of table 5" -----
    const tableMatch = q.match(/table\s*#?\s*(\d+)/);
    if (tableMatch && !/for\s*\d+\s*(people|persons|guests|pax)/.test(q)) {
        const num = parseInt(tableMatch[1]);
        const table = state.tables.find(t => t.tableNumber === num);
        if (!table) return `There is no Table #${num}. Tables are numbered 1 to ${state.tables.length}.`;

        let reply = `Table #${num} (${table.capacity} seats) is ${table.status}.`;
        const order = state.orders[num];
        if (order) {
            const total = calculateOrderTotals(order).finalAmount;
            reply += `\nGuest: ${order.customer.name} [${order.customer.customerType}]` +
                     `\nItems: ${order.items.length}` +
                     `\nCurrent bill: ${money(total)}`;
        }
        return reply;
    }

    // ----- Table for N people: "table for 4 people" -----
    const peopleMatch = q.match(/(\d+)\s*(people|persons|guests|pax|seats)/);
    if (peopleMatch) {
        const need = parseInt(peopleMatch[1]);
        const fits = state.tables.filter(t => t.status === "AVAILABLE" && t.capacity >= need);
        if (fits.length === 0) return `No free table can seat ${need} people right now. You can add them to the Waiting Queue.`;
        fits.sort((a, b) => a.capacity - b.capacity);   // smallest table that fits first
        return `Free tables for ${need} people:\n` +
               fits.map(t => `• Table #${t.tableNumber} (${t.capacity} seats)`).join("\n") +
               `\nBest fit: Table #${fits[0].tableNumber}`;
    }

    // ----- Free / available tables -----
    if (/(free|available|empty|vacant)/.test(q) && q.includes("table")) {
        const free = state.tables.filter(t => t.status === "AVAILABLE");
        if (free.length === 0) return "All tables are occupied right now 😅";
        return `${free.length} of ${state.tables.length} tables are free:\n` +
               free.map(t => `• Table #${t.tableNumber} (${t.capacity} seats)`).join("\n");
    }

    // ----- Occupied tables -----
    if (/(occupied|busy|full|taken)/.test(q) && q.includes("table")) {
        const busy = state.tables.filter(t => t.status === "OCCUPIED");
        if (busy.length === 0) return "No table is occupied right now.";
        return `${busy.length} table(s) occupied:\n` +
               busy.map(t => {
                   const o = state.orders[t.tableNumber];
                   return `• Table #${t.tableNumber}` + (o ? ` - ${o.customer.name}` : "");
               }).join("\n");
    }

    // ----- Kitchen queue -----
    if (/(kitchen|kot|cooking|pending order|chef)/.test(q)) {
        const list = state.kitchenQueue;
        if (list.length === 0) return "Kitchen queue is empty ✅";
        return `${list.length} ticket(s) in the kitchen (first = cooked first):\n` +
               list.map((t, i) => `${i + 1}. KOT #${t.ticketId} - Table #${t.tableNumber}` +
                                  (t.isVIPRush ? " ⚡VIP" : "") + ` [${t.status}]`).join("\n");
    }

    // ----- Waiting list -----
    if (/(waiting|waitlist|queue|wait list)/.test(q)) {
        const list = state.waitlist;
        if (list.length === 0) return "Nobody is waiting 🎉";
        return `${list.length} guest(s) waiting (first in line = served first):\n` +
               list.map((w, i) => `${i + 1}. ${w.name} - party of ${w.partySize}` + (w.isVIP ? " ⭐VIP" : "")).join("\n");
    }

    // ----- Revenue / sales -----
    if (/(revenue|sales|earn|collection|income)/.test(q)) {
        const bills = state.auditHistory;
        if (bills.length === 0) return "No bills have been settled yet in this shift.";
        const total = bills.reduce((sum, b) => sum + b.finalAmount, 0);
        return `Shift revenue: ${money(total)}\nBills settled: ${bills.length}\nAverage bill: ${money(total / bills.length)}`;
    }

    // ----- Top selling item -----
    if (/(top|best|popular|most sold)/.test(q)) {
        const qty = {};
        state.auditHistory.forEach(b => b.items.forEach(i => {
            qty[i.menuItem.name] = (qty[i.menuItem.name] || 0) + i.quantity;
        }));
        const sorted = Object.entries(qty).sort((a, b) => b[1] - a[1]);
        if (sorted.length === 0) return "No items sold yet in this shift.";
        return "Top sellers:\n" + sorted.slice(0, 3).map((e, i) => `${i + 1}. ${e[0]} - ${e[1]} sold`).join("\n");
    }

    // ----- Out of stock -----
    if (q.includes("out of stock") || q.includes("unavailable")) {
        const out = state.menu.filter(m => !m.isAvailable);
        if (out.length === 0) return "All menu items are in stock ✅";
        return "Out of stock:\n" + out.map(m => `• ${m.name}`).join("\n");
    }

    // ----- Price of a dish: "price of cold coffee" -----
    const found = state.menu.filter(m => {
        const name = m.name.toLowerCase();
        if (q.includes(name)) return true;
        return name.split(" ").some(w => w.length >= 4 && q.includes(w));
    });
    if (found.length > 0) {
        return found.map(m => `${m.icon} ${m.name} - ${money(m.price)} (${m.category})` +
                              (m.isAvailable ? "" : " - OUT OF STOCK")).join("\n");
    }

    // ----- Full menu -----
    if (q.includes("menu") || q.includes("dish")) {
        return "Menu:\n" + state.menu.map(m => `• ${m.name} - ${money(m.price)}`).join("\n");
    }

    // ----- Nothing matched -----
    return "Sorry, I didn't get that 😅 Type 'help' to see what I can answer.";
}

// ---------- 3. Show messages on screen ----------
function addChatMessage(text, who) {          // who = "user" or "bot"
    const box = document.getElementById("chatbot-messages");
    const div = document.createElement("div");
    div.className = "chat-msg chat-" + who;
    div.textContent = text;                   // textContent keeps it safe
    box.appendChild(div);
    box.scrollTop = box.scrollHeight;         // scroll to newest message
}

function sendChatMessage(text) {
    const input = document.getElementById("chatbot-input");
    const question = (text !== undefined ? text : input.value).trim();
    if (question === "") return;

    addChatMessage(question, "user");
    input.value = "";
    addChatMessage(getBotReply(question), "bot");
}

// ---------- 4. Connect buttons (runs once page is ready) ----------
document.addEventListener("DOMContentLoaded", () => {
    const panel = document.getElementById("chatbot-panel");

    document.getElementById("chatbot-toggle").addEventListener("click", () => {
        panel.classList.toggle("open");
    });
    document.getElementById("chatbot-close").addEventListener("click", () => {
        panel.classList.remove("open");
    });
    document.getElementById("chatbot-send").addEventListener("click", () => sendChatMessage());
    document.getElementById("chatbot-input").addEventListener("keydown", (e) => {
        if (e.key === "Enter") sendChatMessage();
    });
    document.querySelectorAll(".chat-chip").forEach(chip => {
        chip.addEventListener("click", () => sendChatMessage(chip.dataset.q));
    });

    addChatMessage("Hi! I'm the Staff Assistant 🤖 Ask me about tables, kitchen, waiting list or revenue.", "bot");
});