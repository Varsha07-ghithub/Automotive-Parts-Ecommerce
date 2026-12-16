/* Home page: search box, vehicle finder, categories and featured products */
renderNavbar("index");
renderFooter();

// Hero search box -> products page
document.getElementById("heroSearchForm").addEventListener("submit", (e) => {
    e.preventDefault();
    const text = document.getElementById("heroSearchInput").value.trim();
    window.location.href = "products.html" + (text ? "?search=" + encodeURIComponent(text) : "");
});

// Vehicle finder -> products page filtered by vehicle
const makeSelect = document.getElementById("makeSelect");
const modelSelect = document.getElementById("modelSelect");
const yearSelect = document.getElementById("yearSelect");
setupVehicleSelects(makeSelect, modelSelect, yearSelect);

document.getElementById("vehicleForm").addEventListener("submit", (e) => {
    e.preventDefault();
    if (!makeSelect.value) {
        showToast("Please select your vehicle make first.", "warning");
        return;
    }
    const params = new URLSearchParams({ make: makeSelect.value });
    if (modelSelect.value) params.set("model", modelSelect.value);
    if (yearSelect.value) params.set("year", yearSelect.value);
    window.location.href = "products.html?" + params.toString();
});

// Categories
async function loadCategories() {
    const row = document.getElementById("categoryRow");
    try {
        const categories = await api("/categories");
        row.innerHTML = categories.map((c) =>
            '<div class="col-6 col-md-4 col-lg-2"><a class="card category-card h-100" href="products.html?categoryId=' + c.id + '">' +
            '<img src="' + esc(imageFor(null, c.name)) + '" alt="' + esc(c.name) + '">' +
            '<div class="card-body">' + esc(c.name) + "</div></a></div>").join("");
    } catch (error) {
        row.innerHTML = '<div class="alert alert-danger">' + esc(error.message) + "</div>";
    }
}

// Featured products
async function loadFeatured() {
    const row = document.getElementById("featuredRow");
    try {
        const products = await api("/products/featured");
        row.innerHTML = products.length
            ? products.map(productCardHtml).join("")
            : '<div class="text-muted">No featured products yet.</div>';
    } catch (error) {
        row.innerHTML = '<div class="alert alert-danger">' + esc(error.message) + "</div>";
    }
}

bindAddToCart(document.getElementById("featuredRow"));
loadCategories();
loadFeatured();
