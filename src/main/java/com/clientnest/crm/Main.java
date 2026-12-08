package com.clientnest.crm;

import com.clientnest.crm.dao.ConnectionFactory;
import com.clientnest.crm.dao.DataAccessException;
import com.clientnest.crm.dao.EmployeeDao;
import com.clientnest.crm.service.AuthService;
import com.clientnest.crm.service.CustomerService;
import com.clientnest.crm.service.EmployeeService;
import com.clientnest.crm.service.PerformanceService;
import com.clientnest.crm.service.ProductService;
import com.clientnest.crm.service.Session;
import com.clientnest.crm.service.ValidationException;
import com.clientnest.crm.model.Role;
import com.clientnest.crm.ui.AdminMenu;
import com.clientnest.crm.ui.ConsoleIO;
import com.clientnest.crm.ui.CustomerMenu;
import com.clientnest.crm.ui.EmployeeMenu;
import com.clientnest.crm.ui.RoleMenu;

/**
 * Entry point: builds the layers (DAO -> service -> UI), shows the login screen and the role menu.
 * Console version. The window version is ui.swing.SwingApp; both get their services from Services.
 */
public class Main {
    private final ConsoleIO io;
    private final AuthService auth;
    private final CustomerService customers;
    private final ProductService products;
    private final EmployeeService employees;
    private final PerformanceService performance;
    private final EmployeeDao employeeDao;
    private final boolean demo;

    /** Console with MySQL. */
    public Main(ConsoleIO io, ConnectionFactory db) { this(io, Services.database(db)); }

    /** Console with any storage (database or demo). */
    public Main(ConsoleIO io, Services s) {
        this.io = io;
        this.auth = s.auth;
        this.customers = s.customers;
        this.products = s.products;
        this.employees = s.employees;
        this.performance = s.performance;
        this.employeeDao = s.employeeDao;
        this.demo = s.demo;
    }

    /**
     * Start options:
     *   (no argument)      window (Swing) version; uses MySQL from db.properties, or demo data if MySQL does not answer
     *   --demo             window version with demo data
     *   --console          console version with MySQL
     *   --console --demo   console version with demo data
     */
    public static void main(String[] args) {
        boolean demo = false, console = false;
        for (String a : args) {
            if ("--demo".equalsIgnoreCase(a)) demo = true;
            if ("--console".equalsIgnoreCase(a)) console = true;
        }
        if (!console && !java.awt.GraphicsEnvironment.isHeadless()) {
            com.clientnest.crm.ui.swing.SwingApp.start(demo);
            return;
        }
        ConsoleIO io = new ConsoleIO();
        try {
            if (demo) {
                new Main(io, Services.demo()).run();
                return;
            }
            ConnectionFactory db = ConnectionFactory.fromProperties();
            db.getConnection().close();
            new Main(io, db).run();
        } catch (ConsoleIO.InputClosedException e) {
            io.println();
        } catch (DataAccessException e) {
            io.error(e.getMessage());
            io.println("Check db.properties and that MySQL is running with the clientnest_crm database (sql/schema.sql, sql/seed.sql).");
            io.println("No database? Start the demo instead:  java -jar dist/clientnest-crm.jar --console --demo");
            System.exit(1);
        } catch (Exception e) {
            io.error("Unexpected error: " + e);
            System.exit(1);
        }
    }

    /** Login screen: choose the role, then enter ID (administrator: username) and password. Loops until exit. */
    public void run() {
        while (true) {
            io.title("ClientNest CRM - Customer Management System" + (demo ? "  [DEMO]" : ""));
            if (demo) {
                io.println("  DEMO MODE: data is kept in memory, nothing is saved. Test logins:");
                io.println("    Administrator  admin / admin123");
                io.println("    Employee       ID 1..4 / liwei123, aziza123, chenjie123, bobur123");
                io.println("    Customer       ID 1..6 / zhang123, dilnoza123, wang123, jasur123, liu123, malika123");
                io.println("");
            }
            io.println("  1. Administrator");
            io.println("  2. Employee");
            io.println("  3. Customer");
            io.println("  0. Exit");
            int choice = io.number("Log in as", 0, 3);
            if (choice == 0) {
                io.println("Goodbye.");
                return;
            }
            Role role = choice == 1 ? Role.ADMIN : choice == 2 ? Role.EMPLOYEE : Role.CUSTOMER;
            String id = io.line(role == Role.ADMIN ? "Username" : role == Role.EMPLOYEE ? "Employee ID" : "Customer ID");
            String password = io.password("Password");
            Session session;
            try {
                session = auth.login(role, id, password);
            } catch (ValidationException e) {
                io.error(e.getMessage());
                continue;
            } catch (DataAccessException e) {
                io.error("Database error: " + e.getMessage());
                continue;
            }
            io.ok("Welcome, " + session.getName() + " (" + session.getRole() + ").");
            menuFor(session).run();
        }
    }

    private RoleMenu menuFor(Session session) {
        switch (session.getRole()) {
            case ADMIN:
                return new AdminMenu(io, session, auth, customers, products, performance, employeeDao.findAll());
            case EMPLOYEE:
                return new EmployeeMenu(io, session, employees, performance);
            default:
                return new CustomerMenu(io, session, customers, products, auth);
        }
    }
}
