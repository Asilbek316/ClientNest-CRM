package com.clientnest.crm.ui;

import com.clientnest.crm.model.ConsumptionReport;
import com.clientnest.crm.model.Customer;
import com.clientnest.crm.model.Employee;
import com.clientnest.crm.model.EmployeePerformance;
import com.clientnest.crm.model.Product;
import com.clientnest.crm.service.AuthService;
import com.clientnest.crm.service.CustomerService;
import com.clientnest.crm.service.PerformanceService;
import com.clientnest.crm.service.ProductService;
import com.clientnest.crm.service.Session;
import com.clientnest.crm.service.ValidationException;
import com.clientnest.crm.service.Validator;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

/** Administrator: customer management, queries and statistics, lock screen. */
public class AdminMenu extends RoleMenu {
    static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final int MAX_UNLOCK_TRIES = 3;

    private final AuthService auth;
    private final CustomerService customers;
    private final ProductService products;
    private final PerformanceService performance;
    private final List<Employee> employees;
    private boolean forcedLogout;

    public AdminMenu(ConsoleIO io, Session session, AuthService auth, CustomerService customers,
                     ProductService products, PerformanceService performance, List<Employee> employees) {
        super(io, session);
        this.auth = auth;
        this.customers = customers;
        this.products = products;
        this.performance = performance;
        this.employees = employees;
    }

    @Override protected String title() { return "Administrator"; }

    @Override
    protected String[] options() {
        return new String[] {
            "Add customer",
            "Modify customer",
            "Delete customer",
            "Query customer information",
            "Query products purchased by a customer",
            "Search products",
            "Employee performance report",
            "Lock screen"
        };
    }

    @Override
    protected void handle(int choice) {
        switch (choice) {
            case 1: addCustomer(); break;
            case 2: modifyCustomer(); break;
            case 3: deleteCustomer(); break;
            case 4: queryCustomers(); break;
            case 5: purchasedProducts(); break;
            case 6: searchProducts(); break;
            case 7: performanceReport(); break;
            case 8: lockScreen(); break;
            default: break;
        }
    }

    @Override protected boolean endSession() { return forcedLogout; }

    private void addCustomer() {
        io.title("Add customer");
        Customer c = new Customer();
        c.setName(io.line("Name"));
        c.setContact(io.line("Contact (phone or e-mail)"));
        c.setAddress(io.line("Address"));
        String credit = io.line("Credit A-E (empty = C)");
        c.setCredit(credit.isEmpty() ? 'C' : Validator.credit(credit));
        printProducts(io, products.listProducts(session));
        c.setProductIds(Validator.productIds(io.line("Purchased product IDs, comma separated (empty = none)")));
        c.setConsumptionTime(parseTime(io.line("Latest consumption time yyyy-MM-dd HH:mm (empty = none)")));
        c.setOwnerEmployeeId(chooseOwner(null));
        c.setConsumptionAmount(Validator.amount(io.line("Accumulated consumption amount (empty = 0)"), "Consumption amount"));
        String password = io.password("Initial password (6+ chars, letter and digit)");
        int id = customers.addCustomer(session, c, password);
        io.ok("Customer #" + id + " added. The customer logs in with ID " + id + ".");
    }

    private void modifyCustomer() {
        io.title("Modify customer");
        Customer c = customers.getCustomer(session, io.number("Customer ID", 1, Integer.MAX_VALUE));
        io.println("Press Enter to keep the current value.");
        c.setName(io.edit("Name", c.getName()));
        c.setContact(io.edit("Contact", c.getContact()));
        c.setAddress(io.edit("Address", c.getAddress()));
        c.setCredit(Validator.credit(io.edit("Credit A-E", String.valueOf(c.getCredit()))));
        String ids = io.edit("Purchased product IDs ('-' = none)", c.getProductIds());
        c.setProductIds("-".equals(ids) ? "" : Validator.productIds(ids));
        String time = io.edit("Latest consumption time yyyy-MM-dd HH:mm ('-' = none)",
                c.getConsumptionTime() == null ? "" : c.getConsumptionTime().format(TIME));
        c.setConsumptionTime("-".equals(time) ? null : parseTime(time));
        c.setOwnerEmployeeId(chooseOwner(c.getOwnerEmployeeId()));
        c.setConsumptionAmount(Validator.amount(io.edit("Accumulated consumption amount", c.getConsumptionAmount().toPlainString()),
                "Consumption amount"));
        customers.updateCustomer(session, c);
        io.ok("Customer #" + c.getCustomerId() + " updated.");
    }

    private void deleteCustomer() {
        io.title("Delete customer");
        Customer c = customers.getCustomer(session, io.number("Customer ID", 1, Integer.MAX_VALUE));
        io.println("Customer #" + c.getCustomerId() + " " + c.getName() + ", " + c.getContact());
        if (io.confirm("Delete this customer?")) {
            customers.deleteCustomer(session, c.getCustomerId());
            io.ok("Customer deleted.");
        } else {
            io.println("Cancelled.");
        }
    }

    private void queryCustomers() {
        io.title("Query customer information");
        List<Customer> list = customers.searchCustomers(session, io.line("ID, name, contact or address (empty = all)"));
        printCustomers(io, list);
    }

    static void printCustomers(ConsoleIO io, List<Customer> list) {
        TablePrinter t = new TablePrinter("ID", "Name", "Contact", "Address", "Credit", "Product IDs", "Consumption time",
                "Employee", "Consumption amount");
        for (Customer c : list)
            t.row(c.getCustomerId(), c.getName(), c.getContact(), c.getAddress(), c.getCredit(),
                    c.getProductIds().isEmpty() ? "-" : c.getProductIds(),
                    c.getConsumptionTime() == null ? "-" : c.getConsumptionTime().format(TIME),
                    c.getOwnerEmployeeId() == null ? "-" : "#" + c.getOwnerEmployeeId() + " " + c.getOwnerName(),
                    ConsoleIO.money(c.getConsumptionAmount()));
        t.print(io);
    }

    private void purchasedProducts() {
        io.title("Products purchased by a customer");
        ConsumptionReport r = customers.purchasedProducts(session, io.number("Customer ID", 1, Integer.MAX_VALUE));
        io.println("Customer #" + r.getCustomer().getCustomerId() + " " + r.getCustomer().getName());
        printConsumption(io, r);
    }

    static void printConsumption(ConsoleIO io, ConsumptionReport r) {
        printProducts(io, r.getProducts());
        if (!r.getProducts().isEmpty()) {
            StringBuilder sb = new StringBuilder("By type:");
            for (Map.Entry<String, Integer> e : r.getProductsByType().entrySet()) sb.append(' ').append(e.getKey()).append('=').append(e.getValue());
            io.println(sb.toString());
        }
        io.println("Latest consumption time       : " + (r.getConsumptionTime() == null ? "-" : r.getConsumptionTime().format(TIME)));
        io.println("Accumulated consumption amount: " + ConsoleIO.money(r.getConsumptionAmount()));
    }

    static LocalDateTime parseTime(String text) {
        if (text == null || text.trim().isEmpty()) return null;
        try {
            return LocalDateTime.parse(text.trim(), TIME);
        } catch (DateTimeParseException e) {
            throw new ValidationException("Time must look like 2026-11-20 14:30.");
        }
    }

    private void searchProducts() {
        io.title("Search products");
        List<Product> list = products.searchProducts(session, io.line("ID, name or type (empty = all)"));
        printProducts(io, list);
    }

    static void printProducts(ConsoleIO io, List<Product> list) {
        TablePrinter t = new TablePrinter("ID", "Product", "Type", "Production date", "Price");
        for (Product p : list) t.row(p.getProductId(), p.getProductName(), p.getProductType(), p.getProductionDate(), ConsoleIO.money(p.getPrice()));
        t.print(io);
    }

    private void performanceReport() {
        io.title("Employee performance report");
        List<EmployeePerformance> rows = performance.report(session);
        TablePrinter t = new TablePrinter("Rank", "Employee", "Department", "Customers", "Sales", "Plans done", "On plan", "Profit achieved");
        for (EmployeePerformance p : rows)
            t.row(p.getRank(), "#" + p.getEmployeeId() + " " + p.getEmployeeName(), p.getDepartment(), p.getCustomerCount(),
                    ConsoleIO.money(p.getSalesAmount()), p.getPlansDone() + "/" + p.getPlanCount() + " (" + p.getCompletionRate() + "%)",
                    p.getOnPlanRate() + "%", ConsoleIO.money(p.getAchievedProfit()) + " / " + ConsoleIO.money(p.getPlannedProfit()));
        t.print(io);
        BigDecimal[] sum = PerformanceService.totals(rows);
        io.println("Team sales: " + ConsoleIO.money(sum[0]) + "   Planned profit: " + ConsoleIO.money(sum[1])
                + "   Achieved profit: " + ConsoleIO.money(sum[2]));
        io.println("Sales = accumulated consumption of the employee's customers. Ranking: sales, then plan completion rate.");
    }

    private void lockScreen() {
        auth.lock(session);
        for (int tries = 1; tries <= MAX_UNLOCK_TRIES; tries++) {
            io.title("SYSTEM LOCKED");
            io.println("Locked by " + session.getName() + ". Enter the password to unlock.");
            if (auth.unlock(session, io.password("Password"))) {
                io.ok("Unlocked.");
                return;
            }
            io.error("Wrong password (" + tries + "/" + MAX_UNLOCK_TRIES + ").");
        }
        io.error("Too many wrong passwords. You have been logged out.");
        forcedLogout = true;
    }

    /** Lets the admin pick the employee in charge; empty keeps the current one, 0 = none. */
    private Integer chooseOwner(Integer current) {
        io.println("Employees: ");
        for (Employee e : employees) io.println("  " + e.getEmployeeId() + " - " + e.getName() + " (" + e.getDepartment() + ")");
        Integer v = io.optionalNumber("Employee in charge ID (0 = none, empty = " + (current == null ? "none" : "#" + current) + ")");
        if (v == null) return current;
        return v == 0 ? null : v;
    }
}
