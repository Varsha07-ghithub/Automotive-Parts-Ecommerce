/* Admin dashboard: manage products and customer orders */
renderNavbar("admin");
renderFooter();

if (requireLogin() && !isAdmin()) {
    document.getElementById("adminContent").innerHTML =
        '<div class="alert alert-danger">Only administrators can open this page. <a href="index.html">Go to home</a></div>';
} else if (isLoggedIn()) {
    initAdmin();
}

function initAdmin() {
    const productTable = document.getElementById("productTable");
    const orderTable = document.getElementById("orderTable");
    const modalEl = document.getElementById("productModal");
    const modal = new bootstrap.Modal(modalEl);
    const form = document.getElementById("productForm");
    const modalError = document.getElementById("modalError");
    const STATUSES = ["PLACED", "CONFIRMED", "SHIPPED", "DELIVERED", "CANCELLED"];

    let categories = [];
    let products = [];

    /* ---------------- Products ---------------- */
    async function loadProducts() {
        try {
            products = await api("/products");
            document.getElementById("productCount").textContent = products.length + " products";
            productTable.innerHTML = products.map((p) =>
                "<tr>" +
                '<td><img class="admin-thumb" src="' + esc(imageFor(p.imageUrl, p.categoryName)) + '" alt="" onerror="this.onerror=null;this.src=\'images/accessories.svg\'"></td>' +
                '<td class="fw-semibold">' + esc(p.name) + "</td>" +
                "<td>" + esc(p.categoryName) + "</td>" +
                '<td class="text-nowrap">' + formatPrice(p.price) + "</td>" +
                "<td>" + (p.stockQuantity === 0 ? '<span class="badge text-bg-danger">0</span>' : p.stockQuantity) + "</td>" +
                "<td>" + (p.featured ? '<i class="bi bi-star-fill text-warning"></i>' : "") + "</td>" +
                '<td class="text-end text-nowrap">' +
                '<button class="btn btn-sm btn-outline-primary me-1" data-edit="' + p.id + '"><i class="bi bi-pencil"></i></button>' +
                '<button class="btn btn-sm btn-outline-danger" data-delete="' + p.id + '"><i class="bi bi-trash"></i></button></td></tr>').join("");
        } catch (error) {
            productTable.innerHTML = '<tr><td colspan="7" class="text-danger">' + esc(error.message) + "</td></tr>";
        }
    }

    function openModal(product) {
        form.reset();
        modalError.classList.add("d-none");
        form.querySelectorAll(".is-invalid").forEach((el) => el.classList.remove("is-invalid"));
        document.getElementById("modalTitle").textContent = product ? "Edit Product" : "Add Product";
        document.getElementById("productId").value = product ? product.id : "";
        if (product) {
            document.getElementById("pName").value = product.name;
            document.getElementById("pCategory").value = product.categoryId;
            document.getElementById("pPrice").value = product.price;
            document.getElementById("pStock").value = product.stockQuantity;
            document.getElementById("pImage").value = product.imageUrl || "";
            document.getElementById("pDescription").value = product.description || "";
            document.getElementById("pFeatured").checked = product.featured;
        }
        modal.show();
    }

    document.getElementById("addProductBtn").addEventListener("click", () => openModal(null));

    productTable.addEventListener("click", async (e) => {
        const editButton = e.target.closest("[data-edit]");
        const deleteButton = e.target.closest("[data-delete]");
        if (editButton) {
            openModal(products.find((p) => p.id === Number(editButton.dataset.edit)));
        } else if (deleteButton) {
            const product = products.find((p) => p.id === Number(deleteButton.dataset.delete));
            if (!confirm('Delete "' + product.name + '"? This cannot be undone.')) return;
            try {
                await api("/admin/products/" + product.id, { method: "DELETE" });
                showToast("Product deleted.");
                loadProducts();
            } catch (error) {
                showToast(error.message, "danger");
            }
        }
    });

    form.addEventListener("submit", async (e) => {
        e.preventDefault();
        modalError.classList.add("d-none");

        const name = document.getElementById("pName");
        const price = document.getElementById("pPrice");
        const stock = document.getElementById("pStock");
        const nameOk = name.value.trim().length > 0;
        const priceOk = Number(price.value) > 0;
        const stockOk = stock.value !== "" && Number(stock.value) >= 0 && Number.isInteger(Number(stock.value));
        name.classList.toggle("is-invalid", !nameOk);
        price.classList.toggle("is-invalid", !priceOk);
        stock.classList.toggle("is-invalid", !stockOk);
        if (!nameOk || !priceOk || !stockOk) return;

        const categorySelect = document.getElementById("pCategory");
        const categoryName = categorySelect.options[categorySelect.selectedIndex].text;
        const id = document.getElementById("productId").value;
        const body = {
            name: name.value.trim(),
            description: document.getElementById("pDescription").value.trim(),
            price: Number(price.value),
            stockQuantity: Number(stock.value),
            imageUrl: document.getElementById("pImage").value.trim() || imageFor(null, categoryName),
            featured: document.getElementById("pFeatured").checked,
            categoryId: Number(categorySelect.value),
            universalFit: document.getElementById("pUniversal").checked
        };

        const button = document.getElementById("saveProductBtn");
        button.disabled = true;
        try {
            if (id) {
                await api("/admin/products/" + id, { method: "PUT", body: body });
                showToast("Product updated.");
            } else {
                await api("/admin/products", { method: "POST", body: body });
                showToast("Product added.");
            }
            modal.hide();
            loadProducts();
        } catch (error) {
            modalError.textContent = error.message;
            modalError.classList.remove("d-none");
        }
        button.disabled = false;
    });

    /* ---------------- Orders ---------------- */
    async function loadOrders() {
        try {
            const orders = await api("/admin/orders");
            orderTable.innerHTML = orders.length ? orders.map((o) =>
                "<tr>" +
                '<td class="text-nowrap fw-semibold">#' + o.id + '<div class="small text-muted fw-normal">' + formatDate(o.orderDate) + "</div></td>" +
                "<td>" + esc(o.customerName) + '<div class="small text-muted">' + esc(o.customerEmail) + "</div></td>" +
                '<td class="small">' + o.items.map((i) => esc(i.productName) + " x" + i.quantity).join("<br>") +
                '<div class="text-muted mt-1"><i class="bi bi-geo-alt"></i> ' + esc(o.shippingAddress) + "</div></td>" +
                '<td class="text-nowrap fw-semibold">' + formatPrice(o.totalAmount) + "</td>" +
                '<td class="small">' + esc(o.paymentMethod === "COD" ? "COD" : "Online (test)") + "<br><strong>" + esc(o.paymentStatus) + "</strong></td>" +
                "<td>" + (o.status === "CANCELLED"
                    ? '<span class="badge text-bg-danger">CANCELLED</span>'
                    : '<select class="form-select form-select-sm" id="status-' + o.id + '">' +
                      STATUSES.map((s) => '<option value="' + s + '"' + (s === o.status ? " selected" : "") + ">" + s + "</option>").join("") +
                      "</select>") + "</td>" +
                "<td>" + (o.status === "CANCELLED" ? "" :
                    '<button class="btn btn-sm btn-primary" data-update-order="' + o.id + '">Update</button>') + "</td></tr>").join("")
                : '<tr><td colspan="7" class="text-center text-muted py-4">No orders yet.</td></tr>';
        } catch (error) {
            orderTable.innerHTML = '<tr><td colspan="7" class="text-danger">' + esc(error.message) + "</td></tr>";
        }
    }

    orderTable.addEventListener("click", async (e) => {
        const button = e.target.closest("[data-update-order]");
        if (!button) return;
        const id = button.dataset.updateOrder;
        const status = document.getElementById("status-" + id).value;
        if (status === "CANCELLED" && !confirm("Cancel this order? Items will be returned to stock.")) return;
        try {
            await api("/admin/orders/" + id + "/status", { method: "PUT", body: { status: status } });
            showToast("Order #" + id + " is now " + status + ".");
            loadOrders();
            loadProducts();
        } catch (error) {
            showToast(error.message, "danger");
        }
    });

    /* ---------------- Start ---------------- */
    (async function start() {
        try {
            categories = await api("/categories");
            document.getElementById("pCategory").innerHTML =
                categories.map((c) => '<option value="' + c.id + '">' + esc(c.name) + "</option>").join("");
        } catch (error) {
            showToast(error.message, "danger");
        }
        loadProducts();
        loadOrders();
    })();
}
