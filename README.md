# ClientNest CRM — CRM Customer Management System

OOP Comprehensive Practical Training project (Java 8, Swing windows, JDBC, MySQL, three roles).

![Login](docs/img/gui_login.png)

## Demo (no database)
Only Java 8+ is needed: double-click **`demo.bat`** (Linux/macOS: `./demo.sh`). A window opens with the demo data.
Same as `java -jar dist/clientnest-crm.jar --demo`.

- `console.bat` / `./console.sh` start the text (console) version; add `--demo` to run it without MySQL.
- `demo-auto.bat` plays a scripted console tour of all three roles.

| Administrator: overview | Administrator: customers |
|---|---|
| ![Overview](docs/img/gui_admin_overview.png) | ![Customers](docs/img/gui_admin_customers.png) |
| **Employee** | **Customer** |
| ![Employee](docs/img/gui_employee.png) | ![Customer](docs/img/gui_customer.png) |

**How the code is organised:** see **[STRUCTURE.md](STRUCTURE.md)**: layers, database, every class, and how one action flows through the code.

## Quick start (full mode, MySQL)
1. Install a JDK (8 or newer) and MySQL 8.0.
2. Create the database and the application user (as root):
   `mysql -u root -p < sql/create_user.sql`, `mysql -u root -p < sql/schema.sql`, `mysql -u root -p < sql/seed.sql`
3. `db.properties` already uses the user `crm` / `crm12345` created in step 2 (change both places if you want another password).
4. Windows: `run.bat` (builds on first run). Linux/macOS: `./build.sh && ./run.sh`. If MySQL does not answer, the window opens with demo data and says so on the login screen.
5. Tests: `test.bat` or `./test.sh` (system tests rebuild the `clientnest_crm` database).

## Login (seed data)
On the login screen choose the role (Administrator, Employee, Customer), then enter the ID and password.

| Role | ID / username | Password |
|---|---|---|
| Administrator | admin (set in `db.properties`) | admin123 |
| Employee | 1 / 2 / 3 / 4 | liwei123 / aziza123 / chenjie123 / bobur123 |
| Customer | 1 / 2 / 3 / 4 / 5 / 6 | zhang123 / dilnoza123 / wang123 / jasur123 / liu123 / malika123 |

## Data structures (as given by the instructor)
- **Customer:** customerId, name, contact, address, credit, productIds (comma separated), consumptionTime (latest), employee in charge, passwordHash, consumptionAmount (accumulated)
- **Employee:** employeeId, name, department, productId, taskPlanId, salary, employeeType, passwordHash
- **Product:** productId, productName, productionDate, productType, price
- **TaskPlan:** planId, employeeId, customerName, plannedProfit, plannedTime, completedAsPlanned, implementation
- **Feedback:** feedbackId, submitter, feedbackTime, content, productId, status

## Functions
- **Administrator:** add / modify / delete customers, query customer information, query products purchased by a customer, search products, employee performance report, lock screen.
- **Employee:** view basic information, view performance, view work plan, update plan progress.
- **Customer:** view basic information, view consumption information, submit service feedback, change password.

## Folders
- `src/main/java` — application (packages `model`, `dao`, `dao.jdbc`, `dao.memory` (demo), `service`, `util`, `ui` (console), `ui.swing` (windows))
- `src/test/java` — JUnit 4 unit tests and system tests
- `sql/` — `create_user.sql` (database user), `schema.sql` (5 tables and constraints), `seed.sql` (test data)
- `lib/` — JDBC driver (MariaDB Connector/J, works with MySQL) and JUnit. To use MySQL Connector/J, copy `mysql-connector-j.jar` here.
- `docs/` — project report (Word) and diagram sources/images
- Eclipse: File → Import → Existing Projects into Workspace (`.project` / `.classpath` included). Main class: `com.clientnest.crm.Main`.
