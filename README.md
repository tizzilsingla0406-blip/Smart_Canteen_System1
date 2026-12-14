# Smart Canteen Management System
**Core Java + MySQL + JDBC | Console Application | No Maven / Gradle**

## 1. Overview
A beginner-friendly console application for managing a canteen. Customers can browse food, maintain a cart, place orders, pay using cash or a simulated UPI option, track orders and reserve tables. Admins can manage menu prices/items and stock, update order status, view reservations and generate sales reports.

## 2. Features
- Customer registration/session with name and phone details; previous orders can be listed by phone.
- Menu and cart: add/remove items, quantity and stock validation.
- Billing: subtotal, tiered discount, 5% GST and final amount.
- Payment: cash or simulated UPI success/failure (not a real payment gateway).
- JDBC order persistence with PreparedStatement and transaction commit/rollback.
- Inventory deduction only when an order and payment are successfully saved; restocking and low-stock view.
- Reservation availability by table capacity, cancellation and database persistence.
- Admin order search/status update, menu add/update/remove, sales reports.
- Receipt records appended to `data/orders.txt`.

## 3. Technologies
- Java (JDK 17+ recommended)
- OOP, ArrayList, enums, custom exceptions
- MySQL 8.x and JDBC
- MySQL Connector/J JAR
- VS Code / Windows batch scripts

No Maven or Gradle is used.

## 4. Project structure
```text
Smart Canteen System/
  src/
    Main.java
    RestaurantApp.java
    billing/       # Bill, GST, discount, receipt
    database/      # JDBC connection and initial table setup
    exceptions/    # Custom order exceptions
    inventory/     # Inventory model classes
    menu/          # Food item and menu service
    order/         # Cart, order, token and status
    payment/       # Cash and simulated UPI
    report/        # Database sales reports
    reservation/   # Table reservation operations
    storage/       # Transactional order persistence
    users/         # User, Customer, Admin, Staff
    utility/       # IDs, date/time and input helper
  database/setup.sql
  data/orders.txt
  lib/             # Put Connector/J JAR here
  db.properties.example
  compile.bat
  run.bat
  README.md
  TEST_CASES.md
  VIVA_PREPARATION.md
```

## 5. Database architecture
- `customers`: customer identity and contact information.
- `food_items`: menu details and currently available quantity.
- `inventory`: stock and minimum-stock threshold per food item.
- `orders`: customer, token, bill totals, status and payment summary.
- `order_items`: line items belonging to an order.
- `payments`: payment record linked to one order.
- `canteen_tables`: available physical table numbers and capacities.
- `reservations`: customer, selected table, people count, time and status.

Foreign keys connect order items/payments to orders, inventory to food items, and customer records to orders/reservations. Run `database/setup.sql` in MySQL Workbench. The Java startup also checks/creates tables and seeds the initial food menu and tables using `CREATE TABLE IF NOT EXISTS` / `INSERT IGNORE`.

## 6. Setup on Windows + VS Code
1. Install JDK 17 or newer and MySQL Server.
2. Open the extracted project folder in VS Code.
3. Download MySQL Connector/J and copy its `.jar` file into `lib/`.
4. In MySQL Workbench, execute `database/setup.sql`.
5. Copy `db.properties.example` to `db.properties` in the project root.
6. Edit `db.properties` with your local database username and password. Never commit this file.
7. Double-click `compile.bat`, then `run.bat`.

Example local configuration:
```properties
db.url=jdbc:mysql://localhost:3306/smart_canteen?useSSL=false&serverTimezone=UTC
db.username=root
db.password=YOUR_LOCAL_PASSWORD
```
You may alternatively set `CANTEEN_DB_URL`, `CANTEEN_DB_USER`, and `CANTEEN_DB_PASSWORD` environment variables.

## 7. Compile and run from terminal
Run these commands from the project root:
```bat
compile.bat
run.bat
```
Equivalent manual commands:
```bat
if not exist out mkdir out
for /r src %f in (*.java) do @echo "%f">>sources.txt
javac -encoding UTF-8 -cp "lib/*" -d out @sources.txt
java -cp "out;lib/*" Main
```
In a batch file use `%%f` instead of `%f`.

## 8. Demo credentials
- Admin username: `admin`
- Admin password: `admin123`

This is deliberately simple demonstration authentication. Credentials are currently defined in the `Admin` class and are not suitable for production. Customer sign-in is a basic name/phone session, not password-based authentication.

## 9. Workflow
Customer enters name/phone → browses menu → adds/removes cart items → system validates available stock → bill is calculated → customer selects cash or simulated UPI → order, order items, payment and inventory deduction are committed in one JDBC transaction → receipt is printed and appended to text file. Admin can view/update orders, manage menu/stock, inspect reservations and run database reports.

## 10. Testing
See [TEST_CASES.md](TEST_CASES.md). The project was compiled successfully with the available JDK and the console startup/exit path was smoke-tested. Database-backed tests were not run in this environment because MySQL Connector/J and a configured MySQL server/database were not available. Do not treat pending cases as passed.

## 11. Screenshots
Add your own screenshots after running the project locally:
- Customer menu and cart
- Successful order receipt
- Admin dashboard
- Sales report
- Reservation confirmation
- MySQL Workbench tables and sample records

## 12. Known limitations
- UPI is a simulation; it does not connect to a bank or payment gateway.
- Admin credentials are hardcoded demo credentials.
- Customer sign-in is a lightweight session, not secure account authentication.
- Table availability is modelled as one active reservation per table (not date/time-slot-specific).
- Menu item and inventory quantities are both stored and updated together; manual database edits should keep them consistent.
- Database operations require a running MySQL server, correct `db.properties`, and Connector/J in `lib/`.

## 13. Future scope
Secure hashed-password accounts, proper time-slot reservations, real payment gateway integration, detailed audit logs, automated unit/integration tests, and a GUI/web front end.
