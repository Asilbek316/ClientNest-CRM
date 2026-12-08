# ClientNest CRM: how the code is organised

This guide explains the structure of the project: the database, the Java packages, what each class does, and how a user action travels through the layers. Read it next to the code.

---

## 1. Run it first (2 minutes)

**Demo mode, no database needed.** Only Java (JDK 8 or newer) is required.

| Windows | Linux / macOS |
|---|---|
| double-click `demo.bat` | `./demo.sh` |

- A window opens: choose the role, type the ID and password (the demo logins are shown under the button).
- `console.bat --demo` / `./console.sh --demo` run the same program as a text (console) version.
- Demo mode starts with the same test data as `sql/seed.sql`, kept in memory. Nothing is saved after you close it.
- `demo-auto.bat` / `demo-auto.sh` play a scripted console tour through all three roles on the screen.

**Full mode, with MySQL / MariaDB:**

```
mysql -u root -p < sql/create_user.sql
mysql -u root -p < sql/schema.sql
mysql -u root -p < sql/seed.sql
run.bat            (or ./build.sh && ./run.sh)
```

**Logins.** On the first screen choose the role, then enter the ID and the password.

| Role | ID | Password |
|---|---|---|
| 1 Administrator | `admin` | `admin123` |
| 2 Employee | `1` `2` `3` `4` | `liwei123` `aziza123` `chenjie123` `bobur123` |
| 3 Customer | `1` … `6` | `zhang123` `dilnoza123` `wang123` `jasur123` `liu123` `malika123` |

---

## 2. The big picture: 4 layers

```
 ┌──────────────────────────────────────────────────────────────┐
 │ ui.swing  SwingApp, AdminView, EmployeeView, CustomerView,  │  windows (default)
 │ ui        AdminMenu, EmployeeMenu, CustomerMenu, ConsoleIO  │  console version (--console)
 └───────────────▲──────────────────────────────────────────────┘
                 │ calls
 ┌───────────────┴──────────────────────────────────────────────┐
 │ service   AuthService, CustomerService, EmployeeService,     │  business rules, validation,
 │           ProductService, PerformanceService, Validator      │  who may do what (Session)
 └───────────────▲──────────────────────────────────────────────┘
                 │ calls (only INTERFACES)
 ┌───────────────┴──────────────────────────────────────────────┐
 │ dao       CustomerDao, EmployeeDao, ProductDao, ...          │  "how do I load / save X"
 │   ├── dao.jdbc    JdbcCustomerDao ... → SQL → MySQL          │  normal mode
 │   └── dao.memory  MemoryStore        → HashMaps              │  demo mode
 └───────────────▲──────────────────────────────────────────────┘
                 │ fills / returns
 ┌───────────────┴──────────────────────────────────────────────┐
 │ model     Customer, Employee, Product, TaskPlan, Feedback    │  plain data classes (POJOs)
 └──────────────────────────────────────────────────────────────┘
```

**Rule:** each layer talks only to the layer below it.
- The UI never writes SQL.
- The services never print anything.
- `Main` connects the layers together. This is the only place that knows whether the data comes from MySQL or from memory, which is why the demo mode needed no change in `service` or `ui`.
- The window version (`ui.swing`) and the console version (`ui`) call exactly the same services, so every rule and check is written once.

---

## 3. Database (`sql/`)

| File | What it does |
|---|---|
| `create_user.sql` | creates the MySQL user `crm` / `crm12345` that the program uses |
| `schema.sql` | creates the database `clientnest_crm` and its 5 tables with all constraints |
| `seed.sql` | test data: 6 products, 4 employees, 10 work plans, 6 customers, 3 feedback rows |

### Tables and relations

```
 product (product_id PK)
    ▲            ▲                       ▲
    │ product_id │ product_id            │ product_id
 employee ───────┘                    feedback (feedback_id PK, status PENDING/RESOLVED)
 (employee_id PK, salary ≥ 0, type SALES/SERVICE/MANAGER)
    ▲   │ task_plan_id (current plan)
    │   ▼
    │ task_plan (plan_id PK, employee_id FK, implementation NOT_STARTED/IN_PROGRESS/DONE)
    │
    │ owner_employee_id (employee in charge)
 customer (customer_id PK, contact UNIQUE, credit A–E, consumption_amount ≥ 0)
```

- **PRIMARY KEY**: every table has an auto-increment id.
- **FOREIGN KEY**: for example, a customer's `owner_employee_id` must exist in `employee`. If the employee is deleted, the field becomes NULL (`ON DELETE SET NULL`).
- **CHECK** and **UNIQUE**: the database itself refuses bad data, such as a negative price, a credit grade "Z" or a duplicate phone number. Java also validates the same things (see `Validator`), but the database is the last line of defence.
- **Passwords** are never stored as plain text. They are saved as PBKDF2 hashes (`util/PasswordHasher`).

---

## 4. Java packages (`src/main/java/com/clientnest/crm/`)

### `model`: data only (fields + getters/setters)
| Class | Table / meaning |
|---|---|
| `Customer` | `customer` row (+ `ownerName` joined from `employee`) |
| `Employee` | `employee` row (+ `productName` joined from `product`) |
| `Product`, `TaskPlan`, `Feedback` | one row of each table |
| `EmployeePerformance` | one line of the performance report (calculated, not a table) |
| `ConsumptionReport` | "products purchased by a customer" result |
| `Role`, `EmployeeType`, `PlanStatus`, `FeedbackStatus` | enums = allowed values (same as the CHECK constraints) |
| `LoginUser` | who is logged in (id, name, role, password hash) |

### `dao`: data access *interfaces*
`CustomerDao`, `EmployeeDao`, `ProductDao`, `TaskPlanDao`, `FeedbackDao`, `PerformanceDao` only *declare* methods, for example `Customer findById(int id)` or `List<Customer> search(String keyword)`. `ConnectionFactory` reads `db.properties` and opens JDBC connections. `DataAccessException` wraps `SQLException` so upper layers don't depend on JDBC.

### `dao.jdbc`: the real SQL
| Class | SQL it runs |
|---|---|
| `JdbcSupport` | shared helper: `PreparedStatement` + parameters + `ResultSet` → objects |
| `JdbcCustomerDao` | `SELECT … LEFT JOIN employee`, `INSERT`, `UPDATE`, `DELETE`, search with `LIKE ?` |
| `JdbcEmployeeDao`, `JdbcProductDao`, `JdbcTaskPlanDao`, `JdbcFeedbackDao` | the same idea for the other tables |
| `JdbcPerformanceDao` | one aggregate query (sub-selects with `COUNT` / `SUM`) for the report |

All SQL uses `?` parameters (PreparedStatement), so SQL injection is not possible.

### `dao.memory`: demo mode
`MemoryStore` implements **the same interfaces** with `HashMap`s and the same seed data. Because services depend only on interfaces, they cannot tell the difference. This is the main idea of the DAO pattern.

### `service`: business logic
| Class | Responsibility |
|---|---|
| `AuthService` | login for the 3 roles, password check, lock screen, change password |
| `Session` | the logged-in user; `require(Role)` throws `AccessDeniedException` if the role is wrong |
| `CustomerService` | add / modify / delete / query customers, customer's purchased products, submit feedback |
| `EmployeeService` | employee's own info, work plans, update plan progress |
| `ProductService` | list and search products |
| `PerformanceService` | ranks employees (sales, then plan completion rate) |
| `Validator` | all input rules (phone/e-mail format, credit A–E, money, dates, password strength) → `ValidationException` |

### `ui`: console screens
| Class | What the user sees |
|---|---|
| `ConsoleIO` | reading numbers/lines/passwords, printing titles, `[OK]` and `[!]` messages |
| `TablePrinter` | prints lists as aligned tables |
| `RoleMenu` | base class: menu loop, catches errors so the program never crashes |
| `AdminMenu`, `EmployeeMenu`, `CustomerMenu` | the three role menus (they extend `RoleMenu`) |

### `ui.swing`: window version (Swing)
| Class | What the user sees |
|---|---|
| `SwingApp` | the main window: login screen (role buttons, ID, password), then the dashboard of the role; header with *Lock screen* and *Log out*. Connects to MySQL in the background; if that fails it uses demo data and says so |
| `AdminView` | tabs **Overview** (totals + bar chart of sales per employee + chart of customers per credit grade, drawn with Java 2D), **Customers** (table, live search, add / modify / delete / purchased products), **Products** (search), **Employee performance** (ranking) |
| `CustomerDialog` | the add / modify customer form (products as check boxes, employee as a list) |
| `EmployeeView` | rank and rates as tiles, own profile, own work plans with *Update progress* |
| `CustomerView` | own profile and purchases, feedback form, change password |
| `UiKit` | shared colours, fonts, buttons, tables and the error handling: a `ValidationException` from a service becomes a friendly message box |

Lock screen: the administrator's window is covered by a password box; three wrong passwords log out (same rule as the console).

### `util`
`PasswordHasher`: PBKDF2 (120,000 iterations, random salt) to hash and verify passwords.

### `Main`
- Reads the arguments: no argument opens the window version, `--demo` uses `MemoryStore` instead of MySQL, `--console` starts the text version.
- `Services` creates the DAOs and the services in one place (`Services.database(db)` or `Services.demo()`); `Main` and `SwingApp` both use it.

---

## 5. Follow one action through the code

**Example: the administrator adds a customer**

1. `AdminMenu.addCustomer()` asks for name, contact, address, credit, products, time, employee, amount and password via `ConsoleIO`.
2. It calls `CustomerService.addCustomer(session, customer, password)`.
3. The service checks the session (`session.require(Role.ADMIN)`) and runs `Validator` on every field. It also checks the business rules: the products and the employee exist, the contact is not used (`customerDao.contactExists`), and the time is not in the future.
4. It hashes the password with `PasswordHasher`.
5. It calls `customerDao.insert(customer)`:
   - in normal mode, `JdbcCustomerDao` runs `INSERT INTO customer (...) VALUES (?, ?, …)` and returns the generated id;
   - in demo mode, `MemoryStore` puts the object into a `HashMap`.
6. The menu prints `[OK] Customer #7 added.`

If any rule fails, a `ValidationException` travels up and `RoleMenu` prints `[!] <message>`. The user stays in the menu.

**Example: login**

`Main.run()` → `AuthService.login(role, id, password)`. The service handles each role differently:
- **admin**: compares with `db.properties`;
- **employee**: `employeeDao.findById`;
- **customer**: `customerDao.findById`.

It then verifies the hash and returns a `Session`. `Main` picks the menu for `session.getRole()`.

---

## 6. Tests (`src/test/java`)

- `service/*Test`: unit tests of every service rule. They use an in-memory store, so no database is needed.
- `system/JdbcSystemTest`: runs the real JDBC classes against MySQL. Before each test it rebuilds the database from `schema.sql` and `seed.sql`.
- `system/ConsoleSystemTest`: types a whole session into `Main` and checks the screen output.
- Run them with `test.bat` / `./test.sh`, or in Eclipse: right-click `src/test/java` → Run As → JUnit Test.

---

## 7. Suggested reading order

1. `sql/schema.sql`: what data exists.
2. `model/Customer.java`: how a table becomes a class.
3. `dao/CustomerDao.java`, then `dao/jdbc/JdbcCustomerDao.java`: interface vs. SQL implementation.
4. `service/CustomerService.java` + `service/Validator.java`: the rules.
5. `ui/swing/AdminView.java` (window) or `ui/AdminMenu.java` (console): how the screen uses the service.
6. `Services.java` and `Main.java`: how everything is connected (and how `--demo` swaps the storage).
7. `dao/memory/MemoryStore.java`: the same interfaces without a database.

## 8. Eclipse

1. File → Import → General → *Existing Projects into Workspace* → select this folder.
2. Main class: `com.clientnest.crm.Main`.
3. Run As → Java Application opens the window. Without MySQL it switches to demo data by itself.
4. Optional, Run → Run Configurations → Arguments → Program arguments: `--demo` (demo data) or `--console` (text version).
