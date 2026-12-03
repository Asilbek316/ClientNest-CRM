package com.clientnest.crm.service;

import static com.clientnest.crm.service.AuthServiceTest.message;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.clientnest.crm.model.ConsumptionReport;
import com.clientnest.crm.model.Customer;
import com.clientnest.crm.model.Feedback;
import com.clientnest.crm.model.FeedbackStatus;
import com.clientnest.crm.model.Role;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.Before;
import org.junit.Test;

public class CustomerServiceTest {
    private InMemoryStore store;
    private CustomerService service;
    private Session admin;

    @Before public void setUp() {
        store = InMemoryStore.sample();
        service = new CustomerService(store.customerDao, store.employeeDao, store.productDao, store.feedbackDao);
        admin = store.admin();
    }

    private static Customer input(String contact) {
        Customer c = new Customer();
        c.setName("Test Person");
        c.setContact(contact);
        c.setAddress("Tashkent");
        c.setCredit('b');
        c.setProductIds(" 2, 1 ");
        c.setConsumptionTime(LocalDateTime.of(2026, 11, 20, 10, 0));
        c.setOwnerEmployeeId(1);
        c.setConsumptionAmount(new BigDecimal("2750.00"));
        return c;
    }

    @Test public void addCustomerStoresAllFieldsAndCanLogIn() {
        int id = service.addCustomer(admin, input("+998900000001"), "test1234");
        Customer c = store.customers.get(id);
        assertEquals('B', c.getCredit());
        assertEquals("2,1", c.getProductIds());
        assertEquals(new BigDecimal("2750.00"), c.getConsumptionAmount());
        assertEquals(Integer.valueOf(1), c.getOwnerEmployeeId());
        assertEquals(id, store.login(Role.CUSTOMER, String.valueOf(id), "test1234").customerId());
    }

    @Test public void duplicateContactIsRejected() {
        assertEquals("Another customer already has contact +8613800000001.",
                message(() -> service.addCustomer(admin, input("+8613800000001"), "test1234")));
    }

    @Test public void unknownProductOrEmployeeIsRejected() {
        Customer c = input("+998900000002");
        c.setProductIds("1,9");
        assertEquals("Product #9 does not exist.", message(() -> service.addCustomer(admin, c, "test1234")));
        Customer d = input("+998900000002");
        d.setOwnerEmployeeId(7);
        assertEquals("Employee #7 does not exist.", message(() -> service.addCustomer(admin, d, "test1234")));
    }

    @Test public void negativeAmountAndFutureTimeAreRejected() {
        Customer c = input("+998900000003");
        c.setConsumptionAmount(new BigDecimal("-1"));
        assertEquals("Consumption amount cannot be negative.", message(() -> service.addCustomer(admin, c, "test1234")));
        Customer d = input("+998900000003");
        d.setConsumptionTime(LocalDateTime.now().plusDays(2));
        assertEquals("Consumption time cannot be in the future.", message(() -> service.addCustomer(admin, d, "test1234")));
    }

    @Test public void updateKeepsOwnContactAndPassword() {
        Customer c = service.getCustomer(admin, 1);
        c.setAddress("Shanghai");
        service.updateCustomer(admin, c);
        assertEquals("Shanghai", store.customers.get(1).getAddress());
        assertEquals(1, store.zhang().customerId());
    }

    @Test public void deleteCustomer() {
        service.deleteCustomer(admin, 1);
        assertTrue(store.customers.isEmpty());
        assertEquals("Customer #1 does not exist.", message(() -> service.deleteCustomer(admin, 1)));
    }

    @Test(expected = AccessDeniedException.class) public void employeeCannotAddCustomers() {
        service.addCustomer(store.liWei(), input("+998900000004"), "test1234");
    }

    @Test(expected = AccessDeniedException.class) public void customerCannotSearchOtherCustomers() {
        service.searchCustomers(store.zhang(), "");
    }

    @Test public void purchasedProductsFromProductIds() {
        ConsumptionReport r = service.purchasedProducts(admin, 1);
        assertEquals(3, r.getProducts().size());
        assertEquals("Scanner", r.getProducts().get(1).getProductName());
        assertEquals(Integer.valueOf(2), r.getProductsByType().get("Hardware"));
        assertEquals("[Hardware, Software]", r.getProductsByType().keySet().toString());
        assertEquals(new BigDecimal("3170.00"), r.getConsumptionAmount());
        assertEquals(service.myConsumption(store.zhang()).getProducts().size(), 3);
    }

    @Test public void customerSubmitsFeedback() {
        int id = service.submitFeedback(store.zhang(), 2, "The scanner works well.");
        Feedback f = store.feedback.get(id - 1);
        assertEquals("Zhang Min", f.getSubmitter());
        assertEquals(Integer.valueOf(2), f.getProductId());
        assertEquals(FeedbackStatus.PENDING, f.getStatus());
    }

    @Test public void feedbackValidation() {
        Session me = store.zhang();
        assertEquals("Feedback must have at least 5 characters.", message(() -> service.submitFeedback(me, null, "ok")));
        assertEquals("Product #9 does not exist.", message(() -> service.submitFeedback(me, 9, "Very good service.")));
    }
}
