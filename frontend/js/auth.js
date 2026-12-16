/* Login and Register pages (same script, it checks which form is on the page) */
renderNavbar("");
renderFooter();

const formError = document.getElementById("formError");

function showFormError(message) {
    formError.textContent = message;
    formError.classList.remove("d-none");
}

/** Only allow redirecting to our own pages, e.g. "cart.html" or "products.html?make=Honda". */
function safeNextPage() {
    const next = new URLSearchParams(window.location.search).get("next");
    return next && /^[a-z\-]+\.html(\?[^\s]*)?$/i.test(next) ? next : null;
}

function finishLogin(authResponse) {
    setSession(authResponse.token, authResponse.user);
    const next = safeNextPage();
    if (next) {
        window.location.href = next;
    } else {
        window.location.href = authResponse.user.role === "ADMIN" ? "admin.html" : "index.html";
    }
}

const loginForm = document.getElementById("loginForm");
if (loginForm) {
    loginForm.addEventListener("submit", async (e) => {
        e.preventDefault();
        formError.classList.add("d-none");
        const email = document.getElementById("email");
        const password = document.getElementById("password");
        email.classList.toggle("is-invalid", !email.checkValidity());
        password.classList.toggle("is-invalid", !password.value);
        if (!email.checkValidity() || !password.value) return;

        const button = document.getElementById("submitBtn");
        button.disabled = true;
        try {
            finishLogin(await api("/auth/login", {
                method: "POST", body: { email: email.value.trim(), password: password.value }
            }));
        } catch (error) {
            showFormError(error.message);
            button.disabled = false;
        }
    });
}

const registerForm = document.getElementById("registerForm");
if (registerForm) {
    registerForm.addEventListener("submit", async (e) => {
        e.preventDefault();
        formError.classList.add("d-none");
        const fullName = document.getElementById("fullName");
        const email = document.getElementById("email");
        const phone = document.getElementById("phone");
        const password = document.getElementById("password");
        const confirm = document.getElementById("confirmPassword");

        const checks = [
            [fullName, fullName.value.trim().length > 0],
            [email, email.checkValidity() && email.value.trim().length > 0],
            [phone, phone.value === "" || phone.checkValidity()],
            [password, password.value.length >= 6],
            [confirm, confirm.value === password.value && confirm.value.length > 0]
        ];
        let valid = true;
        checks.forEach(([el, ok]) => {
            el.classList.toggle("is-invalid", !ok);
            if (!ok) valid = false;
        });
        if (!valid) return;

        const button = document.getElementById("submitBtn");
        button.disabled = true;
        try {
            finishLogin(await api("/auth/register", {
                method: "POST",
                body: {
                    fullName: fullName.value.trim(),
                    email: email.value.trim(),
                    password: password.value,
                    phone: phone.value.trim()
                }
            }));
        } catch (error) {
            showFormError(error.message);
            button.disabled = false;
        }
    });
}
