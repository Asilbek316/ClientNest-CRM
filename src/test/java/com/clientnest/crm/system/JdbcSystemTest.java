package com.clientnest.crm.system;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.clientnest.crm.dao.ConnectionFactory;
import com.clientnest.crm.dao.jdbc.JdbcCustomerDao;
import com.clientnest.crm.dao.jdbc.JdbcEmployeeDao;
import com.clientnest.crm.dao.jdbc.JdbcFeedbackDao;
import com.clientnest.crm.dao.jdbc.JdbcPerformanceDao;
import com.clientnest.crm.dao.jdbc.JdbcProductDao;
import com.clientnest.crm.dao.jdbc.JdbcTaskPlanDao;
import com.clientnest.crm.model.ConsumptionReport;
import com.clientnest.crm.model.Customer;
import com.clientnest.crm.model.Employee;
import com.clientnest.crm.model.EmployeePerformance;
import com.clientnest.crm.model.PlanStatus;
import com.clientnest.crm.model.Role;
import com.clientnest.crm.model.TaskPlan;
import com.clientnest.crm.service.AuthService;
import com.clientnest.crm.service.CustomerService;
import com.clientnest.crm.service.PerformanceService;
import com.clientnest.crm.service.Session;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

/** System tests: real JDBC DAOs + services against MySQL with the seed data. */
public class JdbcSystemTest {
    private ConnectionFactory db;
    private AuthService auth;
    private CustomerService customers;
    private Session admin;

    @Before public void setUp() {
        db = TestDatabase.fresh();
        JdbcCustomerDao customerDao = new JdbcCustomerDao(db);
        JdbcEmployeeDao employeeDao = new JdbcEmployeeDao(db);
        auth = new AuthService(employeeDao, customerDao, db.getAdminUsername(), db.getAdminPasswordHash());
        customers = new CustomerService(customerDao, employeeDao, new JdbcProductDao(db), new JdbcFeedbackDao(db));
        admin = auth.login(Role.ADMIN, "admin", "admin123");
    }

    private int count(String sql) throws Exception {
        try (Connection c = db.getConnection(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    @Test public void seedUsersLogIn() {
        assertEquals("Aziza Karimova", auth.login(Role.EMPLOYEE, "2", "aziza123").getName());
        assertEquals("Malika Nazarova", auth.login(Role.CUSTOMER, "6", "malika123").getName());
    }

    @Test public void employeeRecordHasTeacherFields() {
        Employee e = new JdbcEmployeeDao(db).findById(1);
        assertEquals("Sales", e.getDepartment());
        assertEquals(Integer.valueOf(1), e.getProductId());
        assertEquals("CRM Standard License", e.getProductName());
        assertEquals(Integer.valueOf(3), e.getTaskPlanId());
    }

    @Test public void searchByNameContactAndId() {
        assertEquals(6, customers.searchCustomers(admin, "").size());
        assertEquals("Wang Fang", customers.searchCustomers(admin, "wang").get(0).getName());
        assertEquals("Jasur Rahimov", customers.searchCustomers(admin, "93555").get(0).getName());
        assertEquals("Liu Yang", customers.searchCustomers(admin, "liuyang@").get(0).getName());
        boolean byId = false;
        for (Customer c : customers.searchCustomers(admin, "5")) byId |= c.getCustomerId() == 5;
        assertTrue(byId);
    }

    @Test public void addUpdateDeleteCustomer() throws Exception {
        Customer c = new Customer();
        c.setName("Test Person");
        c.setContact("+998900000001");
        c.setAddress("Fergana");
        c.setCredit('B');
        c.setProductIds("3,1");
        c.setConsumptionTime(LocalDateTime.of(2026, 11, 25, 9, 30));
        c.setOwnerEmployeeId(2);
        c.setConsumptionAmount(new BigDecimal("3000.00"));
        int id = customers.addCustomer(admin, c, "test1234");
        assertEquals(7, id);
        assertEquals(id, auth.login(Role.CUSTOMER, "7", "test1234").getUser().getId());
        Customer saved = customers.getCustomer(admin, id);
        assertEquals("3,1", saved.getProductIds());
        assertEquals("Aziza Karimova", saved.getOwnerName());
        saved.setOwnerEmployeeId(null);
        saved.setConsumptionTime(null);
        customers.updateCustomer(admin, saved);
        assertNull(customers.getCustomer(admin, id).getOwnerEmployeeId());
        assertNull(customers.getCustomer(admin, id).getConsumptionTime());
        customers.deleteCustomer(admin, id);
        assertEquals(0, count("SELECT COUNT(*) FROM customer WHERE customer_id = 7"));
    }

    @Test public void purchasedProductsOfSeedCustomer() {
        ConsumptionReport r = customers.purchasedProducts(admin, 1);
        assertEquals(3, r.getProducts().size());
        assertEquals("Barcode Scanner X2", r.getProducts().get(1).getProductName());
        assertEquals(new BigDecimal("4350.00"), r.getConsumptionAmount());
        assertEquals(LocalDateTime.of(2026, 9, 12, 14, 0), r.getConsumptionTime());
    }

    @Test public void databaseConstraintsHold() {
        String[] bad = {
            "INSERT INTO customer (name, contact, address, credit, password_hash) VALUES ('x', '1', 'a', 'Z', 'h')",
            "INSERT INTO customer (name, contact, address, credit, password_hash) VALUES ('x', '+8613800000001', 'a', 'A', 'h')",
            "INSERT INTO customer (name, contact, address, credit, password_hash, consumption_amount) VALUES ('x', 'c9', 'a', 'A', 'h', -5)",
            "INSERT INTO customer (name, contact, address, credit, password_hash, owner_employee_id) VALUES ('x', 'c8', 'a', 'A', 'h', 99)",
            "INSERT INTO product (product_name, production_date, product_type, price) VALUES ('p', '2026-01-01', 't', -1)",
            "INSERT INTO task_plan (employee_id, customer_name, planned_profit, planned_time, implementation) VALUES (1, 'x', 1, '2026-01-01', 'LATE')",
            "INSERT INTO task_plan (employee_id, customer_name, planned_profit, planned_time) VALUES (99, 'x', 1, '2026-01-01')",
            "INSERT INTO feedback (submitter, feedback_time, content, status) VALUES ('x', NOW(), 'text', 'OPEN')"
        };
        for (String sql : bad) {
            try (Connection c = db.getConnection(); Statement st = c.createStatement()) {
                st.executeUpdate(sql);
                fail("constraint not enforced: " + sql);
            } catch (java.sql.SQLException expected) {
                // ok
            }
        }
    }

    @Test public void performanceFromSeedData() {
        List<EmployeePerformance> r = new PerformanceService(new JdbcPerformanceDao(db)).report(admin);
        assertEquals("Aziza Karimova", r.get(0).getEmployeeName());
        assertEquals(new BigDecimal("18000.00"), r.get(0).getSalesAmount());
        assertEquals(2, r.get(0).getCustomerCount());
        assertEquals(2, r.get(0).getPlansDone());
        assertEquals("Li Wei", r.get(1).getEmployeeName());
        assertEquals(50, r.get(1).getOnPlanRate());
        assertEquals(new BigDecimal("33090.00"), PerformanceService.totals(r)[0]);
    }

    @Test public void planProgressIsSaved() {
        JdbcTaskPlanDao plans = new JdbcTaskPlanDao(db);
        assertTrue(plans.updateProgress(3, PlanStatus.DONE, true));
        TaskPlan p = plans.findById(3);
        assertEquals(PlanStatus.DONE, p.getImplementation());
        assertTrue(p.isCompletedAsPlanned());
        assertTrue(plans.updateProgress(3, PlanStatus.IN_PROGRESS, false));
        assertFalse(plans.findById(3).isCompletedAsPlanned());
    }

    @Test public void feedbackIsStored() throws Exception {
        Session me = auth.login(Role.CUSTOMER, "4", "jasur123");
        int id = customers.submitFeedback(me, 4, "Scanner battery lasts long.");
        assertEquals(4, id);
        assertEquals(1, count("SELECT COUNT(*) FROM feedback WHERE feedback_id = 4 AND submitter = 'Jasur Rahimov' "
                + "AND product_id = 4 AND status = 'PENDING'"));
    }

    @Test public void customerPasswordChangeIsSaved() {
        Session me = auth.login(Role.CUSTOMER, "2", "dilnoza123");
        auth.changePassword(me, "dilnoza123", "tashkent7", "tashkent7");
        assertEquals("Dilnoza Tosheva", auth.login(Role.CUSTOMER, "2", "tashkent7").getName());
    }
}
