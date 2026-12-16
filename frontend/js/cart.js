/* Cart page: change quantities, remove items, see the total and place an order */
renderNavbar("cart");
renderFooter();

const cartContent = document.getElementById("cartContent");

function renderCart(cart) {
    if (cart.items.length === 0) {
        cartContent.innerHTML =
            '<div class="empty-state"><i class="bi bi-cart-x"></i><h5 class="mt-2">Your cart is empty</h5>' +
            '<p>Browse our catalogue and add some parts.</p><a href="products.html" class="btn btn-primary">Start shopping</a></div>';
        return;
    }

    const rows = cart.items.map((item) =>
        "<tr>" +
        '<td><div class="d-flex align-items-center gap-3">' +
        '<img class="cart-img" src="' + esc(imageFor(item.imageUrl, "")) + '" alt="" onerror="this.onerror=null;this.src=\'images/accessories.svg\'">' +
        '<div class="fw-semibold">' + esc(item.name) + "</div></div></td>" +
        '<td class="text-nowrap">' + formatPrice(item.unitPrice) + "</td>" +
        '<td><div class="input-group input-group-sm qty-group flex-nowrap">' +
        '<button class="btn btn-outline-secondary" data-action="dec" data-id="' + item.productId + '" data-qty="' + item.quantity + '">-</button>' +
        '<input class="form-control" value="' + item.quantity + '" readonly aria-label="Quantity">' +
        '<button class="btn btn-outline-secondary" data-action="inc" data-id="' + item.productId + '" data-qty="' + item.quantity + '"' +
        (item.quantity >= item.stockQuantity ? " disabled" : "") + ">+</button></div></td>" +
        '<td class="text-nowrap fw-semibold">' + formatPrice(item.subtotal) + "</td>" +
        '<td><button class="btn btn-sm btn-outline-danger" data-action="remove" data-id="' + item.productId + '" title="Remove">' +
        '<i class="bi bi-trash"></i></button></td></tr>').join("");

    cartContent.innerHTML =
        '<div class="row g-4"><div class="col-lg-8">' +
        '<div class="card border-0 shadow-sm"><div class="table-responsive"><table class="table align-middle mb-0">' +
        "<thead><tr><th>Product</th><th>Price</th><th>Quantity</th><th>Subtotal</th><th></th></tr></thead><tbody>" + rows + "</tbody></table></div></div>" +
        '<button class="btn btn-link text-danger mt-2" data-action="clear"><i class="bi bi-x-circle"></i> Clear cart</button></div>' +

        '<div class="col-lg-4"><div class="card border-0 shadow-sm"><div class="card-body">' +
        '<h5 class="fw-bold mb-3">Order Summary</h5>' +
        '<div class="d-flex justify-content-between mb-1"><span>Items</span><span>' + cart.totalItems + "</span></div>" +
        '<div class="d-flex justify-content-between fs-5 fw-bold border-top pt-2 mt-2"><span>Total</span><span>' + formatPrice(cart.totalPrice) + "</span></div>" +
        '<hr><form id="checkoutForm" novalidate>' +
        '<div class="mb-3"><label class="form-label fw-semibold" for="address">Shipping address</label>' +
        '<textarea class="form-control" id="address" rows="3" required minlength="10" maxlength="500" placeholder="House no, street, city, state, PIN code"></textarea>' +
        '<div class="invalid-feedback">Please enter your complete address (at least 10 characters).</div></div>' +
        '<div class="mb-3"><label class="form-label fw-semibold">Payment method</label>' +
        '<div class="form-check"><input class="form-check-input" type="radio" name="payment" id="payCod" value="COD" checked>' +
        '<label class="form-check-label" for="payCod">Cash on Delivery</label></div>' +
        '<div class="form-check"><input class="form-check-input" type="radio" name="payment" id="payTest" value="ONLINE_TEST">' +
        '<label class="form-check-label" for="payTest">Online payment <span class="badge text-bg-warning">TEST MODE</span></label></div>' +
        '<div class="form-text">Test mode: no real money is charged and no card details are needed.</div></div>' +
        '<button class="btn btn-primary w-100" type="submit" id="placeOrderBtn"><i class="bi bi-bag-check"></i> Place Order</button>' +
        "</form></div></div></div></div>";
}

async function loadCart() {
    try {
        renderCart(await api("/cart"));
        updateCartBadge();
    } catch (error) {
        cartContent.innerHTML = '<div class="alert alert-danger">' + esc(error.message) + "</div>";
    }
}

// Buttons inside the cart: + / - / remove / clear
cartContent.addEventListener("click", async (e) => {
    const button = e.target.closest("[data-action]");
    if (!button) return;
    const id = button.dataset.id;
    const qty = Number(button.dataset.qty);
    try {
        let cart;
        if (button.dataset.action === "inc") {
            cart = await api("/cart/items/" + id + "?quantity=" + (qty + 1), { method: "PUT" });
        } else if (button.dataset.action === "dec") {
            cart = await api("/cart/items/" + id + "?quantity=" + (qty - 1), { method: "PUT" });
        } else if (button.dataset.action === "remove") {
            cart = await api("/cart/items/" + id, { method: "DELETE" });
        } else if (button.dataset.action === "clear") {
            if (!confirm("Remove all items from your cart?")) return;
            cart = await api("/cart", { method: "DELETE" });
        }
        if (cart) { renderCart(cart); updateCartBadge(); }
    } catch (error) {
        showToast(error.message, "danger");
        loadCart();
    }
});

// Checkout form
cartContent.addEventListener("submit", async (e) => {
    if (e.target.id !== "checkoutForm") return;
    e.preventDefault();
    const form = e.target;
    const address = document.getElementById("address");
    if (address.value.trim().length < 10) {
        address.classList.add("is-invalid");
        return;
    }
    address.classList.remove("is-invalid");

    const button = document.getElementById("placeOrderBtn");
    button.disabled = true;
    try {
        const order = await api("/orders", {
            method: "POST",
            body: {
                shippingAddress: address.value.trim(),
                paymentMethod: form.querySelector('input[name="payment"]:checked').value
            }
        });
        window.location.href = "orders.html?placed=" + order.id;
    } catch (error) {
        showToast(error.message, "danger");
        button.disabled = false;
        loadCart();
    }
});

if (requireLogin()) loadCart();
