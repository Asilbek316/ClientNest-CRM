# ClientNest CRM — CRM Customer Management System

OOP Comprehensive Practical Training project (Java 8, JDBC, MySQL, console menus for three roles).

## Quick start
1. Install a JDK (8 or newer) and MySQL 8.0.
2. Create the database and the application user (as root):
   `mysql -u root -p < sql/create_user.sql`, `mysql -u root -p < sql/schema.sql`, `mysql -u root -p < sql/seed.sql`
3. `db.properties` already uses the user `crm` / `crm12345` created in step 2 (change both places if you want another password).
4. Windows: `run.bat` (builds on first run). Linux/macOS: `./build.sh && ./run.sh`.
5. Tests: `test.bat` or `./test.sh` (system tests rebuild the `clientnest_crm` database).

## Accounts (seed data)
| Role | Username / password |
|---|---|
| Administrator | admin / admin123 |
| Employee | liwei / liwei123, aziza / aziza123, chenjie / chenjie123, bobur / bobur123 |
| Customer | zhangmin / zhang123, dilnoza / dilnoza123, wangfang / wang123, jasur / jasur123, liuyang / liu123, malika / malika123 |

## Functions
- **Administrator:** add / modify / delete customers, query customer information, query products purchased by a customer, search products, employee performance report, lock screen.
- **Employee:** view basic information, view performance, view work plan, update plan progress.
- **Customer:** view basic information, view consumption information, submit service feedback, change password.

## Folders
- `src/main/java` — application (packages `model`, `dao`, `dao.jdbc`, `service`, `util`, `ui`)
- `src/test/java` — JUnit 4 unit tests and system tests
- `sql/` — `create_user.sql` (database user), `schema.sql` (tables and constraints), `seed.sql` (test data)
- `lib/` — JDBC driver (MariaDB Connector/J, works with MySQL) and JUnit. To use MySQL Connector/J, copy `mysql-connector-j.jar` here.
- `docs/` — project report (Word) and diagram sources/images
- Eclipse: File → Import → Existing Projects into Workspace (`.project` / `.classpath` included). Main class: `com.clientnest.crm.Main`.
