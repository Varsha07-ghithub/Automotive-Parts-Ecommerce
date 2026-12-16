# Automotive Parts E-commerce Website

An online shop where customers can browse, search and buy automotive spare parts and accessories.
Built as a Full Stack Development internship project.

| Part | Technology |
|------|-----------|
| Frontend | HTML, CSS, JavaScript, Bootstrap 5 |
| Backend | Java 17, Spring Boot 3, Spring Web, Spring Data JPA, Spring Security (JWT) |
| Database | MySQL |
| Tools | Maven, Git, GitHub, IntelliJ IDEA / VS Code |

## Features

- **Home page**: hero banner, search bar, vehicle finder, categories, featured products, footer with contact details
- **Register / Login / Logout** with input validation and BCrypt-hashed passwords
- **Product catalogue**: image, name, price, description, stock; 6 categories; search by name; filter by category
- **Vehicle compatibility**: choose make, model and year to see parts that fit
- **Shopping cart**: add, increase / decrease quantity, remove, total price
- **Orders**: place an order, order history, simple status tracker, cancel before shipping
- **Admin dashboard**: add / edit / delete products, view all orders, update order status
- **Payment**: test-mode structure only (`PaymentGateway` interface + `TestPaymentGateway`). No real money and no real card details are used.

## Folder structure

```
automotive-parts-ecommerce/
|-- backend/                         Spring Boot REST API
|   |-- pom.xml                      Maven file: lists all libraries
|   `-- src/main/
|       |-- java/com/autoparts/
|       |   |-- AutomotivePartsApplication.java   starts the app
|       |   |-- entity/       Java classes that become database tables
|       |   |-- repository/   talk to the database (Spring Data JPA)
|       |   |-- service/      business logic (cart, orders, stock, payment)
|       |   |-- controller/   REST API URLs
|       |   |-- dto/          shapes of the JSON sent and received + validation rules
|       |   |-- security/     JWT login, route protection, password hashing, CORS
|       |   |-- exception/    clean JSON error messages
|       |   `-- config/       DataSeeder: creates sample data on first run
|       `-- resources/
|           |-- application.properties        database + security settings
|           `-- application-h2.properties     optional: run without MySQL
|-- frontend/                        Website pages (no build step needed)
|   |-- index.html  products.html  cart.html  orders.html
|   |-- login.html  register.html  admin.html
|   |-- css/style.css                navy / white / blue theme
|   |-- js/                          config.js (API address), app.js (shared code), one file per page
|   `-- images/                      product and banner pictures
|-- .env.example                     list of environment variables
`-- README.md
```

## How to run

### 1. Install the tools

- Java 17 or newer (JDK)
- Maven (IntelliJ IDEA already includes it)
- MySQL Server 8 (or newer)

### 2. Backend

MySQL must be running. The database `autoparts_db` and all tables are created automatically.

Set your MySQL password with an environment variable, then start the app.

Windows (PowerShell):
```powershell
cd backend
$env:DB_PASSWORD="your_mysql_password"
mvn spring-boot:run
```

Mac / Linux:
```bash
cd backend
DB_PASSWORD=your_mysql_password mvn spring-boot:run
```

In IntelliJ: open the `backend` folder, run `AutomotivePartsApplication`, and add `DB_PASSWORD=...` under *Run > Edit Configurations > Environment variables*.

When you see `Started AutomotivePartsApplication`, the API is ready at **http://localhost:8080**.
On the first start it creates sample categories, vehicles, 25 products and the admin account.

**No MySQL yet?** You can try the app with a temporary in-memory database (data disappears when you stop it):
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

### 3. Frontend

Serve the `frontend` folder on any port. Easiest options:

- VS Code: install **Live Server**, right-click `index.html`, choose *Open with Live Server*
- or from a terminal: `cd frontend` then `python -m http.server 5500` and open http://localhost:5500

If your backend is not at `http://localhost:8080`, change the address in `frontend/js/config.js`.

### 4. Log in

| Role | Email | Password |
|------|-------|----------|
| Admin | `admin@autoparts.com` | `Admin@123` |
| Customer | register on the Register page | your own |

Change the admin details before sharing or deploying by setting `ADMIN_EMAIL` and `ADMIN_PASSWORD` before the **first** start (the admin is only created once).

## Environment variables

| Variable | Purpose | Default (development only) |
|----------|---------|-----------------------------|
| `DB_URL` | JDBC URL of MySQL | `jdbc:mysql://localhost:3306/autoparts_db?...` |
| `DB_USERNAME` | MySQL user | `root` |
| `DB_PASSWORD` | MySQL password | empty |
| `JWT_SECRET` | key used to sign login tokens (32+ characters) | a development value |
| `ADMIN_EMAIL` / `ADMIN_PASSWORD` | first admin account | `admin@autoparts.com` / `Admin@123` |
| `CORS_ORIGINS` | allowed frontend addresses | `*` |

Never commit real passwords or secrets to GitHub (`.gitignore` already skips `.env`).

## REST API

Public:

| Method | URL | Purpose |
|--------|-----|---------|
| POST | `/api/auth/register` | create account |
| POST | `/api/auth/login` | login, returns a token |
| GET | `/api/categories` | list categories |
| GET | `/api/products?search=&categoryId=&make=&model=&year=` | list / search / filter products |
| GET | `/api/products/featured` | featured products |
| GET | `/api/products/{id}` | one product |
| GET | `/api/vehicles/makes`, `/models?make=`, `/years?make=&model=` | vehicle dropdown values |

Logged-in users (send header `Authorization: Bearer <token>`):

| Method | URL | Purpose |
|--------|-----|---------|
| GET | `/api/auth/me` | current user |
| GET / DELETE | `/api/cart` | view / clear cart |
| POST | `/api/cart/items` | add item `{productId, quantity}` |
| PUT / DELETE | `/api/cart/items/{productId}` | change quantity (`?quantity=`) / remove |
| POST / GET | `/api/orders` | place order / order history |
| PUT | `/api/orders/{id}/cancel` | cancel own order |

Admin only:

| Method | URL | Purpose |
|--------|-----|---------|
| POST | `/api/admin/products` | add product |
| PUT / DELETE | `/api/admin/products/{id}` | edit / delete product |
| GET | `/api/admin/orders` | all orders |
| PUT | `/api/admin/orders/{id}/status` | update order status |

Quick test from a terminal:
```bash
curl http://localhost:8080/api/categories
curl "http://localhost:8080/api/products?search=brake"
curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" \
     -d '{"email":"admin@autoparts.com","password":"Admin@123"}'
```

## Database tables

`users`, `categories`, `products`, `vehicles`, `product_vehicles` (which part fits which vehicle), `cart`, `cart_items`, `orders`, `order_items`.
Relationships: Category 1-N Product, Product N-N Vehicle, User 1-1 Cart, Cart 1-N CartItem, User 1-N Order, Order 1-N OrderItem.

## Payment (test mode)

`OrderService` only calls the `PaymentGateway` interface. The only implementation, `TestPaymentGateway`, simulates an approved payment and returns a `TEST-XXXXXXXX` reference. To connect Stripe or Razorpay later, add their SDK, write a new class that implements `PaymentGateway` using their **test** keys read from environment variables, and do not put any key in the code.

## Push to GitHub

```bash
cd automotive-parts-ecommerce
git init
git add .
git commit -m "Automotive Parts E-commerce Website - Spring Boot + MySQL + Bootstrap"
git branch -M main
git remote add origin https://github.com/<your-username>/<repo-name>.git
git push -u origin main
```
(Create the empty repository on github.com first.)

## Troubleshooting

- **`Access denied for user 'root'`**: set the correct `DB_PASSWORD`.
- **Frontend shows "Cannot reach the server"**: start the backend first and check `API_BASE` in `frontend/js/config.js`.
- **Port 8080 already in use**: stop the other program, or add `server.port=8081` in `application.properties` and update `config.js`.
- **`release version 17 not supported`**: Maven is using an older Java. Check `java -version` and `JAVA_HOME`.
