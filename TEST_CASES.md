# Test Cases and Execution Record

**Execution status:** Java source compilation passed. Console startup/exit smoke test passed. MySQL-backed tests are **NOT EXECUTED** in the build environment because no MySQL Connector/J JAR or configured MySQL server/database was supplied. Run the pending tests locally before claiming them as passed.

| ID | Scenario | Expected result | Actual result / status |
|---|---|---|---|
| T01 | Valid customer order with sufficient stock and successful payment | Order, items, payment and stock changes commit | Not executed – requires MySQL |
| T02 | Invalid food ID | Item is rejected; no order is saved | Not executed |
| T03 | Zero/negative quantity | Quantity validation rejects it | Not executed |
| T04 | Place order with empty cart | Application asks customer to add items | Not executed |
| T05 | Quantity greater than available stock | Cart/order rejects quantity | Not executed |
| T06 | Cash payment | Payment marked SUCCESS | Not executed – interactive flow |
| T07 | Simulated UPI success | Payment marked SUCCESS; clearly identified as simulation | Not executed – interactive flow |
| T08 | Simulated UPI failure | No stock deduction and no confirmed order | Not executed – interactive flow |
| T09 | Database unavailable | Error is shown; application can still open menu shell | Passed for startup smoke test without Connector/J; database features unavailable |
| T10 | Save order to database | Parent order and item rows are saved | Not executed |
| T11 | Retrieve order after restart | Previously saved order remains available | Not executed |
| T12 | Reserve a suitable free table | Reservation is inserted and confirmation shown | Not executed |
| T13 | Reserve when no suitable table is free | Reservation is rejected | Not executed |
| T14 | Cancel reservation | Status changes to CANCELLED and table becomes available | Not executed |
| T15 | Admin restocks a food item | Inventory and menu quantity increase | Not executed |
| T16 | Admin views low-stock items | Items at/below minimum threshold are listed | Not executed |
| T17 | Wrong admin credentials | Access is denied | Not executed |
| T18 | Admin updates order status | Database status changes for matching Order ID | Not executed |
| T19 | Generate sales report | Totals, revenue, average, popular items and daily sales come from MySQL | Not executed |
| T20 | Receipt file handling | Receipt record appends to data/orders.txt | Not executed – requires successful order flow |
| T21 | Customer menu/cart smoke test without JDBC driver | Fallback menu loads, item can be added and cart total is calculated | Passed: added 2 Burgers; cart showed Rs. 240.00; logout and exit worked |

## Tests actually executed here
1. `javac -encoding UTF-8 -d out` over every Java source file: **PASS**.
2. Ran `Main` with input `3` (Exit), without Connector/J: **PASS** for graceful startup and exit. The app correctly reported that JDBC was unavailable, loaded the fallback menu, accepted a cart item and calculated the cart total.
3. MySQL integration: **NOT TESTED**.

## Local test checklist
- Add Connector/J to `lib/`.
- Configure `db.properties`.
- Run `database/setup.sql`.
- Run `compile.bat` and `run.bat`.
- Execute T01–T20 and replace each pending status with the observed result. Capture screenshots from Workbench and the console for submission evidence.
