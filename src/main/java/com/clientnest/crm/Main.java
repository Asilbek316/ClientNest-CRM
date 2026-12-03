package com.clientnest.crm;

import com.clientnest.crm.dao.ConnectionFactory;
import com.clientnest.crm.dao.DataAccessException;
import com.clientnest.crm.dao.jdbc.JdbcCustomerDao;
import com.clientnest.crm.dao.jdbc.JdbcEmployeeDao;
import com.clientnest.crm.dao.jdbc.JdbcFeedbackDao;
import com.clientnest.crm.dao.jdbc.JdbcPerformanceDao;
import com.clientnest.crm.dao.jdbc.JdbcProductDao;
import com.clientnest.crm.dao.jdbc.JdbcTaskPlanDao;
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

/** Entry point: builds the layers (DAO -> service -> UI), shows the login screen and the role menu. */
public class Main {
    private final ConsoleIO io;
    private final AuthService auth;
    private final CustomerService customers;
    private final ProductService products;
    private final EmployeeService employees;
    private final PerformanceService performance;
    private final JdbcEmployeeDao employeeDao;

    public Main(ConsoleIO io, ConnectionFactory db) {
        this.io = io;
        JdbcProductDao productDao = new JdbcProductDao(db);
        JdbcCustomerDao customerDao = new JdbcCustomerDao(db);
        this.employeeDao = new JdbcEmployeeDao(db);
        this.auth = new AuthService(employeeDao, customerDao, db.getAdminUsername(), db.getAdminPasswordHash());
        this.customers = new CustomerService(customerDao, employeeDao, productDao, new JdbcFeedbackDao(db));
        this.products = new ProductService(productDao);
        this.employees = new EmployeeService(employeeDao, new JdbcTaskPlanDao(db));
        this.performance = new PerformanceService(new JdbcPerformanceDao(db));
    }

    public static void main(String[] args) {
        ConsoleIO io = new ConsoleIO();
        try {
            ConnectionFactory db = ConnectionFactory.fromProperties();
            db.getConnection().close();
            new Main(io, db).run();
        } catch (ConsoleIO.InputClosedException e) {
            io.println();
        } catch (DataAccessException e) {
            io.error(e.getMessage());
            io.println("Check db.properties and that MySQL is running with the clientnest_crm database (sql/schema.sql, sql/seed.sql).");
            System.exit(1);
        } catch (Exception e) {
            io.error("Unexpected error: " + e);
            System.exit(1);
        }
    }

    /** Login screen: choose the role, then enter ID (administrator: username) and password. Loops until exit. */
    public void run() {
        while (true) {
            io.title("ClientNest CRM - Customer Management System");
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
