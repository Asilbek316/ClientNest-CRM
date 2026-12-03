package com.clientnest.crm.ui;

import com.clientnest.crm.model.ConsumptionReport;
import com.clientnest.crm.model.Customer;
import com.clientnest.crm.model.Employee;
import com.clientnest.crm.model.EmployeePerformance;
import com.clientnest.crm.model.Product;
import com.clientnest.crm.model.Purchase;
import com.clientnest.crm.service.AuthService;
import com.clientnest.crm.service.CustomerService;
import com.clientnest.crm.service.PerformanceService;
import com.clientnest.crm.service.ProductService;
import com.clientnest.crm.service.Session;
import com.clientnest.crm.service.Validator;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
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
        c.setPhone(io.line("Phone"));
        c.setEmail(io.line("E-mail (optional)"));
        c.setAddress(io.line("Address"));
        String rating = io.line("Credit rating A-E (empty = C)");
        c.setCreditRating(rating.isEmpty() ? 'C' : Validator.creditRating(rating));
        c.setContactId(chooseContact(null));
        String username = io.line("Login username for the customer");
        String password = io.password("Initial password (6+ chars, letter and digit)");
        int id = customers.addCustomer(session, c, username, password);
        io.ok("Customer #" + id + " added. Login: " + username.trim());
    }

    private void modifyCustomer() {
        io.title("Modify customer");
        Customer c = customers.getCustomer(session, io.number("Customer ID", 1, Integer.MAX_VALUE));
        io.println("Press Enter to keep the current value.");
        c.setName(io.edit("Name", c.getName()));
        c.setPhone(io.edit("Phone", c.getPhone()));
        String email = io.edit("E-mail ('-' to clear)", c.getEmail());
        c.setEmail("-".equals(email) ? null : email);
        c.setAddress(io.edit("Address", c.getAddress()));
        c.setCreditRating(Validator.creditRating(io.edit("Credit rating A-E", String.valueOf(c.getCreditRating()))));
        c.setContactId(chooseContact(c.getContactId()));
        customers.updateCustomer(session, c);
        io.ok("Customer #" + c.getCustomerId() + " updated.");
    }

    private void deleteCustomer() {
        io.title("Delete customer");
        Customer c = customers.getCustomer(session, io.number("Customer ID", 1, Integer.MAX_VALUE));
        io.println("Customer #" + c.getCustomerId() + " " + c.getName() + ", " + c.getPhone());
        io.println("Their purchase records and login account will also be deleted.");
        if (io.confirm("Delete this customer?")) {
            customers.deleteCustomer(session, c.getCustomerId());
            io.ok("Customer deleted.");
        } else {
            io.println("Cancelled.");
        }
    }

    private void queryCustomers() {
        io.title("Query customer information");
        List<Customer> list = customers.searchCustomers(session, io.line("ID, name, phone, e-mail or address (empty = all)"));
        printCustomers(io, list);
    }

    static void printCustomers(ConsoleIO io, List<Customer> list) {
        TablePrinter t = new TablePrinter("ID", "Name", "Phone", "E-mail", "Address", "Credit", "Contact");
        for (Customer c : list)
            t.row(c.getCustomerId(), c.getName(), c.getPhone(), c.getEmail(), c.getAddress(), c.getCreditRating(),
                    c.getContactId() == null ? "-" : "#" + c.getContactId() + " " + c.getContactName());
        t.print(io);
    }

    private void purchasedProducts() {
        io.title("Products purchased by a customer");
        int id = io.number("Customer ID", 1, Integer.MAX_VALUE);
        Customer c = customers.getCustomer(session, id);
        io.println("Customer #" + c.getCustomerId() + " " + c.getName());
        printConsumption(io, customers.purchasedProducts(session, id));
    }

    static void printConsumption(ConsoleIO io, ConsumptionReport r) {
        TablePrinter t = new TablePrinter("No", "Product", "Type", "Qty", "Amount", "Consumption time");
        for (Purchase p : r.getPurchases())
            t.row(p.getPurchaseId(), p.getProductName(), p.getProductType(), p.getQuantity(),
                    ConsoleIO.money(p.getAmount()), p.getConsumptionTime().format(TIME));
        t.print(io);
        if (r.getPurchases().isEmpty()) return;
        io.println("Total: " + ConsoleIO.money(r.getTotalAmount()) + " for " + r.getTotalQuantity() + " item(s)");
        for (Map.Entry<String, BigDecimal> e : r.getAmountByType().entrySet())
            io.println("  " + e.getKey() + ": " + ConsoleIO.money(e.getValue()));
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
        io.println("Ranking: sales, then plan completion rate.");
    }

    private void lockScreen() {
        auth.lock(session);
        for (int tries = 1; tries <= MAX_UNLOCK_TRIES; tries++) {
            io.title("SYSTEM LOCKED");
            io.println("Locked by " + session.getUsername() + ". Enter the password to unlock.");
            if (auth.unlock(session, io.password("Password"))) {
                io.ok("Unlocked.");
                return;
            }
            io.error("Wrong password (" + tries + "/" + MAX_UNLOCK_TRIES + ").");
        }
        io.error("Too many wrong passwords. You have been logged out.");
        forcedLogout = true;
    }

    /** Lets the admin pick the responsible employee; empty keeps the current one, 0 = none. */
    private Integer chooseContact(Integer current) {
        io.println("Employees: ");
        for (Employee e : employees) io.println("  " + e.getEmployeeId() + " - " + e.getName() + " (" + e.getDepartment() + ")");
        Integer v = io.optionalNumber("Contact employee ID (0 = none, empty = " + (current == null ? "none" : "#" + current) + ")");
        if (v == null) return current;
        return v == 0 ? null : v;
    }
}
