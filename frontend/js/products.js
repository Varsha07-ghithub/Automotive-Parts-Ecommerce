/* Shop page: search + category filter + vehicle compatibility filter */
renderNavbar("products");
renderFooter();

const searchInput = document.getElementById("searchInput");
const categorySelect = document.getElementById("categorySelect");
const makeSelect = document.getElementById("makeSelect");
const modelSelect = document.getElementById("modelSelect");
const yearSelect = document.getElementById("yearSelect");
const productRow = document.getElementById("productRow");
const resultInfo = document.getElementById("resultInfo");

async function loadProducts() {
    const params = new URLSearchParams();
    if (searchInput.value.trim()) params.set("search", searchInput.value.trim());
    if (categorySelect.value) params.set("categoryId", categorySelect.value);
    if (makeSelect.value) params.set("make", makeSelect.value);
    if (modelSelect.value) params.set("model", modelSelect.value);
    if (yearSelect.value) params.set("year", yearSelect.value);

    resultInfo.textContent = "Loading...";
    try {
        const products = await api("/products" + (params.toString() ? "?" + params.toString() : ""));
        let info = products.length + " product" + (products.length === 1 ? "" : "s") + " found";
        if (makeSelect.value) {
            info += " for " + makeSelect.value + (modelSelect.value ? " " + modelSelect.value : "") +
                (yearSelect.value ? " (" + yearSelect.value + ")" : "");
        }
        resultInfo.textContent = info;

        productRow.innerHTML = products.length
            ? products.map(productCardHtml).join("")
            : '<div class="empty-state"><i class="bi bi-search"></i><h5 class="mt-2">No products match your filters</h5>' +
              "<p>Try a different search or reset the filters.</p></div>";
    } catch (error) {
        resultInfo.textContent = "";
        productRow.innerHTML = '<div class="alert alert-danger">' + esc(error.message) + "</div>";
    }
}

async function init() {
    const query = new URLSearchParams(window.location.search);
    searchInput.value = query.get("search") || "";

    // Fill the category dropdown
    try {
        const categories = await api("/categories");
        categorySelect.innerHTML = '<option value="">All categories</option>' +
            categories.map((c) => '<option value="' + c.id + '">' + esc(c.name) + "</option>").join("");
        categorySelect.value = query.get("categoryId") || "";
    } catch (error) {
        showToast(error.message, "danger");
    }

    // Fill vehicle dropdowns (and pre-select values from the address bar)
    await setupVehicleSelects(makeSelect, modelSelect, yearSelect, {
        make: query.get("make"), model: query.get("model"), year: query.get("year")
    });

    loadProducts();
}

document.getElementById("filterForm").addEventListener("submit", (e) => {
    e.preventDefault();
    loadProducts();
});

categorySelect.addEventListener("change", loadProducts);

document.getElementById("resetBtn").addEventListener("click", () => {
    searchInput.value = "";
    categorySelect.value = "";
    makeSelect.value = "";
    makeSelect.dispatchEvent(new Event("change"));
    loadProducts();
});

bindAddToCart(productRow);
init();
