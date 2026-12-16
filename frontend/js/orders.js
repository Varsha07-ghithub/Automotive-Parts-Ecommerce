/* Order history page with a simple status tracker */
renderNavbar("orders");
renderFooter();

const ordersContent = document.getElementById("ordersContent");
const TRACK_STEPS = ["PLACED", "CONFIRMED", "SHIPPED", "DELIVERED"];

function statusBadge(status) {
    const colours = { PLACED: "secondary", CONFIRMED: "info", SHIPPED: "primary", DELIVERED: "success", CANCELLED: "danger" };
    return '<span class="badge text-bg-' + (colours[status] || "secondary") + '">' + esc(status) + "</span>";
}

function trackerHtml(status) {
    if (status === "CANCELLED") {
        return '<div class="alert alert-danger py-2 mb-0"><i class="bi bi-x-octagon"></i> This order was cancelled.</div>';
    }
    const current = TRACK_STEPS.indexOf(status);
    return '<div class="status-steps">' + TRACK_STEPS.map((step, i) =>
        '<div class="status-step' + (i <= current ? " done" : "") + '"><div class="dot">' +
        (i <= current ? '<i class="bi bi-check-lg"></i>' : i + 1) + "</div>" + step.charAt(0) + step.slice(1).toLowerCase() + "</div>").join("") + "</div>";
}

function orderHtml(order) {
    const items = order.items.map((i) =>
        '<tr><td>' + esc(i.productName) + '</td><td class="text-end">' + i.quantity + " x " + formatPrice(i.unitPrice) +
        '</td><td class="text-end">' + formatPrice(i.subtotal) + "</td></tr>").join("");
    const canCancel = order.status === "PLACED" || order.status === "CONFIRMED";
    return '<div class="card order-card mb-3"><div class="card-body">' +
        '<div class="d-flex flex-wrap justify-content-between align-items-center mb-2">' +
        '<div><span class="fw-bold">Order #' + order.id + '</span> <span class="text-muted small ms-2">' + formatDate(order.orderDate) + "</span></div>" +
        statusBadge(order.status) + "</div>" +
        trackerHtml(order.status) +
        '<div class="table-responsive mt-3"><table class="table table-sm mb-2"><tbody>' + items + "</tbody></table></div>" +
        '<div class="d-flex flex-wrap justify-content-between align-items-end gap-2">' +
        '<div class="small text-muted"><div><i class="bi bi-geo-alt"></i> ' + esc(order.shippingAddress) + "</div>" +
        "<div><i class=\"bi bi-credit-card\"></i> " + (order.paymentMethod === "COD" ? "Cash on Delivery" : "Online (test mode)") +
        " &middot; Payment: <strong>" + esc(order.paymentStatus) + "</strong>" +
        (order.transactionId ? " &middot; Ref: " + esc(order.transactionId) : "") + "</div></div>" +
        '<div class="text-end"><div class="fs-5 fw-bold">' + formatPrice(order.totalAmount) + "</div>" +
        (canCancel ? '<button class="btn btn-sm btn-outline-danger" data-cancel="' + order.id + '">Cancel order</button>' : "") +
        "</div></div></div></div>";
}

async function loadOrders() {
    try {
        const orders = await api("/orders");
        ordersContent.innerHTML = orders.length
            ? orders.map(orderHtml).join("")
            : '<div class="empty-state"><i class="bi bi-box-seam"></i><h5 class="mt-2">No orders yet</h5>' +
              '<p>Your placed orders will appear here.</p><a href="products.html" class="btn btn-primary">Shop now</a></div>';
    } catch (error) {
        ordersContent.innerHTML = '<div class="alert alert-danger">' + esc(error.message) + "</div>";
    }
}

ordersContent.addEventListener("click", async (e) => {
    const button = e.target.closest("[data-cancel]");
    if (!button) return;
    if (!confirm("Cancel this order?")) return;
    try {
        await api("/orders/" + button.dataset.cancel + "/cancel", { method: "PUT" });
        showToast("Order cancelled.");
        loadOrders();
    } catch (error) {
        showToast(error.message, "danger");
    }
});

if (requireLogin()) {
    const placed = new URLSearchParams(window.location.search).get("placed");
    if (placed) {
        document.getElementById("placedAlert").innerHTML =
            '<div class="alert alert-success"><i class="bi bi-check-circle-fill"></i> Thank you! Your order #' +
            esc(placed) + " has been placed successfully.</div>";
    }
    loadOrders();
}
