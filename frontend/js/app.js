/* ===========================================================
   app.js - code shared by every page:
   login session, API calls, navbar, footer, toasts, product cards
   =========================================================== */

const API_BASE = (window.APP_CONFIG && window.APP_CONFIG.API_BASE) || "http://localhost:8080/api";

/* ---------- Login session (stored in the browser's localStorage) ---------- */
function getToken() { return localStorage.getItem("ap_token"); }

function getUser() {
    try { return JSON.parse(localStorage.getItem("ap_user")); } catch (e) { return null; }
}

function setSession(token, user) {
    localStorage.setItem("ap_token", token);
    localStorage.setItem("ap_user", JSON.stringify(user));
}

function clearSession() {
    localStorage.removeItem("ap_token");
    localStorage.removeItem("ap_user");
}

function isLoggedIn() { return !!getToken() && !!getUser(); }
function isAdmin() { const u = getUser(); return !!u && u.role === "ADMIN"; }

function logout() {
    clearSession();
    window.location.href = "index.html";
}

/** Sends the visitor to the login page if they are not logged in. Returns true when logged in. */
function requireLogin() {
    if (!isLoggedIn()) {
        const here = window.location.pathname.split("/").pop() + window.location.search;
        window.location.href = "login.html?next=" + encodeURIComponent(here);
        return false;
    }
    return true;
}

/* ---------- Talking to the backend ---------- */
async function api(path, options = {}) {
    const headers = {};
    const token = getToken();
    if (token) headers["Authorization"] = "Bearer " + token;
    if (options.body) headers["Content-Type"] = "application/json";

    let response;
    try {
        response = await fetch(API_BASE + path, {
            method: options.method || "GET",
            headers: headers,
            body: options.body ? JSON.stringify(options.body) : undefined
        });
    } catch (e) {
        throw new Error("Cannot reach the server. Please check that the backend is running at " + API_BASE);
    }

    if (response.status === 204) return null;

    let data = null;
    try { data = await response.json(); } catch (e) { /* no JSON body */ }

    if (!response.ok) {
        if (response.status === 401 && token && !(options.keepSession)) {
            clearSession(); // the token has expired or is invalid
        }
        const error = new Error((data && data.message) || "Request failed (" + response.status + ")");
        error.status = response.status;
        error.errors = data && data.errors;
        throw error;
    }
    return data;
}

/* ---------- Small helpers ---------- */

/** Escapes text so data from the server can never inject HTML/JavaScript into the page. */
function esc(value) {
    return String(value == null ? "" : value)
        .replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;").replace(/'/g, "&#39;");
}

function formatPrice(amount) {
    return "₹" + Number(amount).toLocaleString("en-IN", { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

function formatDate(isoString) {
    return new Date(isoString).toLocaleString("en-IN", { dateStyle: "medium", timeStyle: "short" });
}

const CATEGORY_IMAGES = {
    "Engine Parts": "images/engine.svg",
    "Brake Parts": "images/brake.svg",
    "Batteries": "images/battery.svg",
    "Filters": "images/filter.svg",
    "Tyres": "images/tyre.svg",
    "Accessories": "images/accessories.svg"
};

/** Picks the product image, falling back to the category picture. */
function imageFor(url, categoryName) {
    if (url && url.trim()) return url;
    return CATEGORY_IMAGES[categoryName] || "images/accessories.svg";
}

/* ---------- Toast messages (small pop-ups) ---------- */
function showToast(message, type = "success") {
    let container = document.getElementById("toastContainer");
    if (!container) {
        container = document.createElement("div");
        container.id = "toastContainer";
        container.className = "toast-container position-fixed top-0 end-0 p-3";
        document.body.appendChild(container);
    }
    const el = document.createElement("div");
    el.className = "toast align-items-center text-bg-" + type + " border-0";
    el.setAttribute("role", "alert");
    el.innerHTML = '<div class="d-flex"><div class="toast-body">' + esc(message) +
        '</div><button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button></div>';
    container.appendChild(el);
    const toast = new bootstrap.Toast(el, { delay: 3000 });
    toast.show();
    el.addEventListener("hidden.bs.toast", () => el.remove());
}

/* ---------- Navbar and footer ---------- */
function renderNavbar(activePage) {
    const user = getUser();
    const link = (page, label) =>
        '<li class="nav-item"><a class="nav-link' + (activePage === page ? " active" : "") +
        '" href="' + page + '.html">' + label + "</a></li>";

    let accountHtml;
    if (isLoggedIn() && user) {
        accountHtml =
            '<div class="dropdown"><a class="btn btn-outline-light btn-sm dropdown-toggle" href="#" data-bs-toggle="dropdown">' +
            '<i class="bi bi-person-circle"></i> ' + esc(user.fullName.split(" ")[0]) + "</a>" +
            '<ul class="dropdown-menu dropdown-menu-end">' +
            '<li><a class="dropdown-item" href="orders.html"><i class="bi bi-box-seam"></i> My Orders</a></li>' +
            (user.role === "ADMIN" ? '<li><a class="dropdown-item" href="admin.html"><i class="bi bi-speedometer2"></i> Admin Dashboard</a></li>' : "") +
            '<li><hr class="dropdown-divider"></li>' +
            '<li><a class="dropdown-item" href="#" id="logoutLink"><i class="bi bi-box-arrow-right"></i> Logout</a></li></ul></div>';
    } else {
        accountHtml =
            '<a class="btn btn-outline-light btn-sm" href="login.html">Login</a>' +
            '<a class="btn btn-primary btn-sm" href="register.html">Register</a>';
    }

    document.getElementById("navbar").innerHTML =
        '<nav class="navbar navbar-expand-lg navbar-dark site-navbar sticky-top"><div class="container">' +
        '<a class="navbar-brand" href="index.html"><i class="bi bi-gear-wide-connected"></i> Auto<span>Parts</span> Hub</a>' +
        '<button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#mainNav"><span class="navbar-toggler-icon"></span></button>' +
        '<div class="collapse navbar-collapse" id="mainNav">' +
        '<ul class="navbar-nav me-auto mb-2 mb-lg-0">' +
        link("index", "Home") + link("products", "Shop") +
        (isLoggedIn() ? link("orders", "My Orders") : "") + "</ul>" +
        '<form class="nav-search d-flex me-lg-3 mb-2 mb-lg-0" id="navSearchForm">' +
        '<input class="form-control form-control-sm" type="search" id="navSearchInput" placeholder="Search parts..." aria-label="Search">' +
        '<button class="btn btn-primary btn-sm ms-2" type="submit"><i class="bi bi-search"></i></button></form>' +
        '<a class="btn btn-outline-light btn-sm position-relative me-lg-3 mb-2 mb-lg-0" href="cart.html">' +
        '<i class="bi bi-cart3"></i> Cart <span id="cartBadge" class="badge rounded-pill bg-primary cart-badge d-none">0</span></a>' +
        '<div class="d-flex gap-2">' + accountHtml + "</div></div></div></nav>";

    document.getElementById("navSearchForm").addEventListener("submit", (e) => {
        e.preventDefault();
        const text = document.getElementById("navSearchInput").value.trim();
        window.location.href = "products.html" + (text ? "?search=" + encodeURIComponent(text) : "");
    });
    const logoutLink = document.getElementById("logoutLink");
    if (logoutLink) logoutLink.addEventListener("click", (e) => { e.preventDefault(); logout(); });

    updateCartBadge();
}

function renderFooter() {
    document.getElementById("footer").innerHTML =
        '<footer class="site-footer mt-5 pt-5"><div class="container"><div class="row g-4 pb-4">' +
        '<div class="col-md-4"><h6><i class="bi bi-gear-wide-connected"></i> AutoParts Hub</h6>' +
        "<p>Genuine automotive spare parts and accessories for cars and SUVs, delivered to your door.</p></div>" +
        '<div class="col-6 col-md-2"><h6>Shop</h6><ul class="list-unstyled">' +
        '<li><a href="products.html">All Products</a></li><li><a href="cart.html">My Cart</a></li>' +
        '<li><a href="orders.html">My Orders</a></li></ul></div>' +
        '<div class="col-6 col-md-2"><h6>Account</h6><ul class="list-unstyled">' +
        '<li><a href="login.html">Login</a></li><li><a href="register.html">Register</a></li></ul></div>' +
        '<div class="col-md-4"><h6>Contact Us</h6><ul class="list-unstyled">' +
        '<li><i class="bi bi-geo-alt"></i> 12 Service Road, Kochi, Kerala</li>' +
        '<li><i class="bi bi-telephone"></i> +91 98765 43210</li>' +
        '<li><i class="bi bi-envelope"></i> support@autopartshub.example</li>' +
        '<li><i class="bi bi-clock"></i> Mon - Sat, 9 AM to 7 PM</li></ul></div></div>' +
        '<div class="copyright text-center py-3">&copy; 2026 AutoParts Hub. Internship project - payments run in test mode only.</div>' +
        "</div></footer>";
}

/** Shows the number of items in the cart on the navbar button. */
async function updateCartBadge() {
    const badge = document.getElementById("cartBadge");
    if (!badge || !isLoggedIn()) return;
    try {
        const cart = await api("/cart");
        badge.textContent = cart.totalItems;
        badge.classList.toggle("d-none", cart.totalItems === 0);
    } catch (e) { /* ignore: badge is only a convenience */ }
}

/* ---------- Product cards ---------- */
function productCardHtml(p) {
    const inStock = p.stockQuantity > 0;
    const stockHtml = !inStock
        ? '<span class="badge text-bg-danger">Out of stock</span>'
        : (p.stockQuantity <= 10
            ? '<span class="badge text-bg-warning">Only ' + p.stockQuantity + " left</span>"
            : '<span class="badge text-bg-success">In stock</span>');
    return '<div class="col-6 col-md-4 col-lg-3"><div class="card product-card h-100">' +
        '<img src="' + esc(imageFor(p.imageUrl, p.categoryName)) + '" alt="' + esc(p.name) + '" loading="lazy" ' +
        "onerror=\"this.onerror=null;this.src='images/accessories.svg'\">" +
        '<div class="card-body d-flex flex-column">' +
        '<div class="mb-2"><span class="badge category-tag">' + esc(p.categoryName) + "</span></div>" +
        '<h5 class="card-title">' + esc(p.name) + "</h5>" +
        '<p class="card-text">' + esc(p.description || "") + "</p>" +
        '<div class="mt-auto"><div class="d-flex justify-content-between align-items-center mb-2">' +
        '<span class="price">' + formatPrice(p.price) + "</span>" + stockHtml + "</div>" +
        '<button class="btn btn-primary w-100" data-add-id="' + p.id + '"' + (inStock ? "" : " disabled") + ">" +
        '<i class="bi bi-cart-plus"></i> Add to Cart</button></div></div></div></div>';
}

/** Makes every "Add to Cart" button inside a container work. */
function bindAddToCart(container) {
    container.addEventListener("click", async (e) => {
        const button = e.target.closest("[data-add-id]");
        if (!button) return;
        await addToCart(Number(button.dataset.addId), 1);
    });
}

async function addToCart(productId, quantity) {
    if (!isLoggedIn()) {
        showToast("Please log in to add items to your cart.", "warning");
        setTimeout(() => {
            const here = window.location.pathname.split("/").pop() + window.location.search;
            window.location.href = "login.html?next=" + encodeURIComponent(here);
        }, 900);
        return;
    }
    try {
        await api("/cart/items", { method: "POST", body: { productId: productId, quantity: quantity } });
        showToast("Added to your cart.");
        updateCartBadge();
    } catch (error) {
        showToast(error.message, "danger");
    }
}

/* ---------- Vehicle dropdowns (make -> model -> year), used on home and shop pages ---------- */
async function setupVehicleSelects(makeEl, modelEl, yearEl, preset = {}) {
    const fill = (el, values, placeholder) => {
        el.innerHTML = '<option value="">' + placeholder + "</option>" +
            values.map((v) => '<option value="' + esc(v) + '">' + esc(v) + "</option>").join("");
        el.disabled = values.length === 0;
    };

    fill(makeEl, [], "Select make");
    fill(modelEl, [], "Select model");
    fill(yearEl, [], "Select year");

    try {
        fill(makeEl, await api("/vehicles/makes"), "Select make");
    } catch (e) {
        showToast(e.message, "danger");
        return;
    }

    makeEl.addEventListener("change", async () => {
        fill(modelEl, [], "Select model");
        fill(yearEl, [], "Select year");
        if (makeEl.value) {
            fill(modelEl, await api("/vehicles/models?make=" + encodeURIComponent(makeEl.value)), "Select model");
        }
    });
    modelEl.addEventListener("change", async () => {
        fill(yearEl, [], "Select year");
        if (makeEl.value && modelEl.value) {
            fill(yearEl, await api("/vehicles/years?make=" + encodeURIComponent(makeEl.value) +
                "&model=" + encodeURIComponent(modelEl.value)), "Select year");
        }
    });

    // Pre-select values coming from the page address (?make=...&model=...&year=...)
    if (preset.make) {
        makeEl.value = preset.make;
        fill(modelEl, await api("/vehicles/models?make=" + encodeURIComponent(preset.make)), "Select model");
        if (preset.model) {
            modelEl.value = preset.model;
            fill(yearEl, await api("/vehicles/years?make=" + encodeURIComponent(preset.make) +
                "&model=" + encodeURIComponent(preset.model)), "Select year");
            if (preset.year) yearEl.value = preset.year;
        }
    }
}
