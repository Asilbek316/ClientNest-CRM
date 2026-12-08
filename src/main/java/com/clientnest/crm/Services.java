package com.clientnest.crm;

import com.clientnest.crm.dao.ConnectionFactory;
import com.clientnest.crm.dao.CustomerDao;
import com.clientnest.crm.dao.EmployeeDao;
import com.clientnest.crm.dao.FeedbackDao;
import com.clientnest.crm.dao.PerformanceDao;
import com.clientnest.crm.dao.ProductDao;
import com.clientnest.crm.dao.TaskPlanDao;
import com.clientnest.crm.dao.jdbc.JdbcCustomerDao;
import com.clientnest.crm.dao.jdbc.JdbcEmployeeDao;
import com.clientnest.crm.dao.jdbc.JdbcFeedbackDao;
import com.clientnest.crm.dao.jdbc.JdbcPerformanceDao;
import com.clientnest.crm.dao.jdbc.JdbcProductDao;
import com.clientnest.crm.dao.jdbc.JdbcTaskPlanDao;
import com.clientnest.crm.dao.memory.MemoryStore;
import com.clientnest.crm.service.AuthService;
import com.clientnest.crm.service.CustomerService;
import com.clientnest.crm.service.EmployeeService;
import com.clientnest.crm.service.PerformanceService;
import com.clientnest.crm.service.ProductService;

/**
 * Wires the layers once: DAO implementations -> services. Both user interfaces (console and window)
 * receive this object, so they share exactly the same business logic.
 */
public final class Services {
    public final AuthService auth;
    public final CustomerService customers;
    public final ProductService products;
    public final EmployeeService employees;
    public final PerformanceService performance;
    public final EmployeeDao employeeDao;
    public final boolean demo;

    private Services(ProductDao productDao, CustomerDao customerDao, EmployeeDao employeeDao, FeedbackDao feedbackDao,
                     TaskPlanDao taskPlanDao, PerformanceDao performanceDao, String adminUser, String adminHash, boolean demo) {
        this.employeeDao = employeeDao;
        this.demo = demo;
        this.auth = new AuthService(employeeDao, customerDao, adminUser, adminHash);
        this.customers = new CustomerService(customerDao, employeeDao, productDao, feedbackDao);
        this.products = new ProductService(productDao);
        this.employees = new EmployeeService(employeeDao, taskPlanDao);
        this.performance = new PerformanceService(performanceDao);
    }

    /** Normal mode: every DAO is a JDBC class that talks to MySQL. */
    public static Services database(ConnectionFactory db) {
        return new Services(new JdbcProductDao(db), new JdbcCustomerDao(db), new JdbcEmployeeDao(db), new JdbcFeedbackDao(db),
                new JdbcTaskPlanDao(db), new JdbcPerformanceDao(db), db.getAdminUsername(), db.getAdminPasswordHash(), false);
    }

    /** Demo mode: the same services, the DAOs keep the seed data in memory. */
    public static Services demo() {
        MemoryStore m = new MemoryStore();
        return new Services(m.productDao, m.customerDao, m.employeeDao, m.feedbackDao, m.taskPlanDao, m.performanceDao,
                MemoryStore.ADMIN_USERNAME, MemoryStore.ADMIN_PASSWORD_HASH, true);
    }
}
