package com.clientnest.crm.service;

import static com.clientnest.crm.service.AuthServiceTest.message;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.clientnest.crm.model.ConsumptionReport;
import com.clientnest.crm.model.Customer;
import com.clientnest.crm.model.FeedbackStatus;
import com.clientnest.crm.model.Role;
import java.math.BigDecimal;
import org.junit.Before;
import org.junit.Test;

public class CustomerServiceTest {
    private InMemoryStore store;
    private CustomerService service;
    private Session admin;

    @Before public void setUp() {
        store = InMemoryStore.sample();
        service = new CustomerService(store.customerDao, store.employeeDao, store.purchaseDao, store.feedbackDao,
                store.productDao, store.accountDao);
        admin = store.login("admin", "admin123");
    }

    private static Customer input(String name, String phone) {
        Customer c = new Customer();
        c.setName(name);
        c.setPhone(phone);
        c.setAddress("Nanjing");
        c.setCreditRating('b');
        c.setContactId(1);
        return c;
    }

    @Test public void addCustomerCreatesLoginAccount() {
        int id = service.addCustomer(admin, input("  Wang Fang ", "+8613800000003"), "wangfang", "wang123");
        assertEquals("Wang Fang", store.customers.get(id).getName());
        assertEquals('B', store.customers.get(id).getCreditRating());
        assertEquals(Role.CUSTOMER, store.accounts.get("wangfang").getRole());
        assertEquals(Integer.valueOf(id), store.accounts.get("wangfang").getCustomerId());
        assertEquals(Role.CUSTOMER, store.login("wangfang", "wang123").getRole());
    }

    @Test public void duplicatePhoneIsRejected() {
        assertEquals("Another customer already has phone +8613800000001.",
                message(() -> service.addCustomer(admin, input("Copy", "+8613800000001"), "copy1", "copy123")));
    }

    @Test public void duplicateUsernameIsRejected() {
        assertEquals("Username 'liwei' is already taken.",
                message(() -> service.addCustomer(admin, input("New", "+8613800000009"), "liwei", "abc1234")));
    }

    @Test public void unknownContactEmployeeIsRejected() {
        Customer c = input("New", "+8613800000009");
        c.setContactId(99);
        assertEquals("Employee #99 does not exist.", message(() -> service.addCustomer(admin, c, "newone", "abc1234")));
    }

    @Test public void updateKeepsOwnPhone() {
        Customer c = service.getCustomer(admin, 1);
        c.setAddress("Shanghai");
        service.updateCustomer(admin, c);
        assertEquals("Shanghai", store.customers.get(1).getAddress());
    }

    @Test public void deleteUnknownCustomerFails() {
        assertEquals("Customer #42 does not exist.", message(() -> service.deleteCustomer(admin, 42)));
        service.deleteCustomer(admin, 1);
        assertNull(store.customers.get(1));
    }

    @Test(expected = AccessDeniedException.class) public void employeeCannotAddCustomers() {
        service.addCustomer(store.login("liwei", "liwei123"), input("X", "+8613800000009"), "xx1", "abc1234");
    }

    @Test(expected = AccessDeniedException.class) public void customerCannotSearchOtherCustomers() {
        service.searchCustomers(store.login("zhangmin", "zhang123"), "");
    }

    @Test public void consumptionTotalsByType() {
        ConsumptionReport r = service.myConsumption(store.login("zhangmin", "zhang123"));
        assertEquals(3, r.getPurchases().size());
        assertEquals(new BigDecimal("3800.00"), r.getTotalAmount());
        assertEquals(5, r.getTotalQuantity());
        assertEquals(new BigDecimal("1400.00"), r.getAmountByType().get("Hardware"));
        assertEquals("[Hardware, Software]", r.getAmountByType().keySet().toString());
    }

    @Test public void customerSubmitsFeedback() {
        int id = service.submitFeedback(store.login("zhangmin", "zhang123"), 2, "  Scanner works well. ");
        assertEquals(1, id);
        assertEquals("Zhang Min", store.feedback.get(0).getSubmitterName());
        assertEquals("Scanner works well.", store.feedback.get(0).getContent());
        assertEquals(FeedbackStatus.PENDING, store.feedback.get(0).getStatus());
    }

    @Test public void feedbackValidation() {
        Session me = store.login("zhangmin", "zhang123");
        assertEquals("Feedback must have at least 5 characters.", message(() -> service.submitFeedback(me, null, "ok")));
        assertEquals("Product #9 does not exist.", message(() -> service.submitFeedback(me, 9, "Good service")));
        assertTrue(store.feedback.isEmpty());
    }
}
