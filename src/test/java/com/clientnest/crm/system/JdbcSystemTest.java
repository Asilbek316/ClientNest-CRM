package com.clientnest.crm.system;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.clientnest.crm.dao.ConnectionFactory;
import com.clientnest.crm.dao.DataAccessException;
import com.clientnest.crm.dao.jdbc.JdbcAccountDao;
import com.clientnest.crm.dao.jdbc.JdbcCustomerDao;
import com.clientnest.crm.dao.jdbc.JdbcEmployeeDao;
import com.clientnest.crm.dao.jdbc.JdbcFeedbackDao;
import com.clientnest.crm.dao.jdbc.JdbcPerformanceDao;
import com.clientnest.crm.dao.jdbc.JdbcProductDao;
import com.clientnest.crm.dao.jdbc.JdbcPurchaseDao;
import com.clientnest.crm.dao.jdbc.JdbcTaskPlanDao;
import com.clientnest.crm.model.Customer;
import com.clientnest.crm.model.EmployeePerformance;
import com.clientnest.crm.model.PlanStatus;
import com.clientnest.crm.model.UserAccount;
import com.clientnest.crm.model.Role;
import com.clientnest.crm.service.AuthService;
import com.clientnest.crm.service.CustomerService;
import com.clientnest.crm.service.PerformanceService;
import com.clientnest.crm.service.Session;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

/** System tests: real JDBC DAOs + services against MySQL with the seed data. */
public class JdbcSystemTest {
    private ConnectionFactory db;
    private CustomerService customers;
    private Session admin;

    @Before public void setUp() {
        db = TestDatabase.fresh();
        JdbcAccountDao accounts = new JdbcAccountDao(db);
        customers = new CustomerService(new JdbcCustomerDao(db), new JdbcEmployeeDao(db), new JdbcPurchaseDao(db),
                new JdbcFeedbackDao(db), new JdbcProductDao(db), accounts);
        admin = new AuthService(accounts).login("admin", "admin123");
    }

    private int count(String sql) throws Exception {
        try (Connection c = db.getConnection(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    @Test public void seedAccountsLogIn() {
        AuthService auth = new AuthService(new JdbcAccountDao(db));
        assertEquals(Role.EMPLOYEE, auth.login("aziza", "aziza123").getRole());
        assertEquals(Role.CUSTOMER, auth.login("malika", "malika123").getRole());
    }

    @Test public void searchByNamePhoneAndId() {
        assertEquals(6, customers.searchCustomers(admin, "").size());
        assertEquals("Wang Fang", customers.searchCustomers(admin, "wang").get(0).getName());
        assertEquals("Jasur Rahimov", customers.searchCustomers(admin, "93555").get(0).getName());
        assertEquals("Liu Yang", customers.searchCustomers(admin, "pudong").get(0).getName());
        assertEquals(1, customers.searchCustomers(admin, "nanjing, gulou").size());
        assertEquals(0, customers.searchCustomers(admin, "%").size());
    }

    @Test public void addThenDeleteCustomerWithAccountAndPurchases() throws Exception {
        Customer c = new Customer();
        c.setName("Test Person");
        c.setPhone("+998900000001");
        c.setAddress("Tashkent");
        c.setCreditRating('C');
        c.setContactId(2);
        int id = customers.addCustomer(admin, c, "testperson", "test1234");
        assertEquals(1, count("SELECT COUNT(*) FROM user_account WHERE customer_id = " + id));
        assertEquals("Aziza Karimova", customers.getCustomer(admin, id).getContactName());

        customers.deleteCustomer(admin, 1);   // seed customer with purchases and an account
        assertEquals(0, count("SELECT COUNT(*) FROM customer WHERE customer_id = 1"));
        assertEquals(0, count("SELECT COUNT(*) FROM purchase WHERE customer_id = 1"));
        assertEquals(0, count("SELECT COUNT(*) FROM user_account WHERE customer_id = 1"));
        assertEquals(1, count("SELECT COUNT(*) FROM feedback WHERE feedback_id = 1 AND customer_id IS NULL"));
    }

    @Test public void failedAccountInsertRollsBackCustomer() throws Exception {
        Customer c = new Customer();
        c.setName("Rollback");
        c.setPhone("+998900000002");
        c.setAddress("x");
        try {
            // username longer than the column (30) makes the second INSERT fail
            new JdbcCustomerDao(db).insert(c, new UserAccount("u234567890123456789012345678901", "h", Role.CUSTOMER, null, null));
            fail("insert should fail");
        } catch (DataAccessException expected) {
            // ok
        }
        assertEquals(0, count("SELECT COUNT(*) FROM customer WHERE phone = '+998900000002'"));
    }

    @Test public void databaseConstraintsHold() {
        String[] bad = {
            "INSERT INTO customer (name, phone, address, credit_rating) VALUES ('x', '1', 'a', 'Z')",
            "INSERT INTO customer (name, phone, address) VALUES ('x', '+8613800000001', 'a')",
            "INSERT INTO product (product_name, production_date, product_type, price) VALUES ('p', '2026-01-01', 't', -1)",
            "INSERT INTO purchase (customer_id, product_id, quantity, amount, consumption_time) VALUES (1, 1, 0, 0, NOW())",
            "INSERT INTO purchase (customer_id, product_id, quantity, amount, consumption_time) VALUES (99, 1, 1, 1, NOW())",
            "INSERT INTO task_plan (contact_id, customer_name, planned_profit, planned_time, status) VALUES (1, 'x', 1, '2026-01-01', 'LATE')",
            "INSERT INTO user_account (username, password_hash, role) VALUES ('bad', 'x', 'CUSTOMER')",
            "DELETE FROM product WHERE product_id = 1"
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
        assertEquals(2, r.get(0).getPlansDone());
        assertEquals("Li Wei", r.get(1).getEmployeeName());
        assertEquals(50, r.get(1).getOnPlanRate());
        assertEquals(new BigDecimal("33090.00"), PerformanceService.totals(r)[0]);
    }

    @Test public void planProgressIsSaved() {
        JdbcTaskPlanDao plans = new JdbcTaskPlanDao(db);
        assertTrue(plans.updateProgress(3, PlanStatus.DONE, true));
        assertEquals(PlanStatus.DONE, plans.findById(3).getStatus());
        assertTrue(plans.findById(3).isCompletedOnPlan());
    }

    @Test public void feedbackIsStored() {
        Session me = new AuthService(new JdbcAccountDao(db)).login("jasur", "jasur123");
        int id = customers.submitFeedback(me, 4, "Scanner battery lasts long.");
        com.clientnest.crm.model.Feedback f = new JdbcFeedbackDao(db).findByCustomer(4).get(0);
        assertNotNull(f);
        assertEquals(id, f.getFeedbackId());
        assertEquals("Jasur Rahimov", f.getSubmitterName());
        assertEquals("Barcode Scanner X2", f.getProductName());
    }
}
