package com.clientnest.crm.service;

import com.clientnest.crm.dao.CustomerDao;
import com.clientnest.crm.dao.EmployeeDao;
import com.clientnest.crm.dao.FeedbackDao;
import com.clientnest.crm.dao.ProductDao;
import com.clientnest.crm.model.ConsumptionReport;
import com.clientnest.crm.model.Customer;
import com.clientnest.crm.model.Feedback;
import com.clientnest.crm.model.FeedbackStatus;
import com.clientnest.crm.model.Product;
import com.clientnest.crm.model.Role;
import com.clientnest.crm.util.PasswordHasher;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Customer management (administrator) and the customer's own functions
 * (basic information, consumption information, feedback).
 */
public class CustomerService {
    private final CustomerDao customerDao;
    private final EmployeeDao employeeDao;
    private final ProductDao productDao;
    private final FeedbackDao feedbackDao;

    public CustomerService(CustomerDao customerDao, EmployeeDao employeeDao, ProductDao productDao, FeedbackDao feedbackDao) {
        this.customerDao = customerDao;
        this.employeeDao = employeeDao;
        this.productDao = productDao;
        this.feedbackDao = feedbackDao;
    }

    // ---------- administrator ----------

    /** Adds a customer; the initial login password is stored as a hash. Returns the new customer ID. */
    public int addCustomer(Session session, Customer input, String password) {
        session.require(Role.ADMIN);
        Customer c = validated(input, 0);
        Validator.password(password);
        c.setPasswordHash(PasswordHasher.hash(password));
        return customerDao.insert(c);
    }

    public void updateCustomer(Session session, Customer input) {
        session.require(Role.ADMIN);
        if (customerDao.findById(input.getCustomerId()) == null)
            throw new ValidationException("Customer #" + input.getCustomerId() + " does not exist.");
        Customer c = validated(input, input.getCustomerId());
        c.setCustomerId(input.getCustomerId());
        customerDao.update(c);
    }

    public void deleteCustomer(Session session, int customerId) {
        session.require(Role.ADMIN);
        if (!customerDao.delete(customerId)) throw new ValidationException("Customer #" + customerId + " does not exist.");
    }

    public Customer getCustomer(Session session, int customerId) {
        session.require(Role.ADMIN);
        Customer c = customerDao.findById(customerId);
        if (c == null) throw new ValidationException("Customer #" + customerId + " does not exist.");
        return c;
    }

    /** Query basic customer information by ID, name, contact or address. Empty keyword = all. */
    public List<Customer> searchCustomers(Session session, String keyword) {
        session.require(Role.ADMIN);
        return keyword == null || keyword.trim().isEmpty() ? customerDao.findAll() : customerDao.search(keyword);
    }

    /** Query the products purchased by a customer. */
    public ConsumptionReport purchasedProducts(Session session, int customerId) {
        return report(getCustomer(session, customerId));
    }

    // ---------- customer ----------

    public Customer myProfile(Session session) {
        Customer c = customerDao.findById(session.customerId());
        if (c == null) throw new ValidationException("Your customer record no longer exists.");
        return c;
    }

    public ConsumptionReport myConsumption(Session session) {
        return report(myProfile(session));
    }

    /** Submits service feedback; productId may be null when it is about the service in general. */
    public int submitFeedback(Session session, Integer productId, String content) {
        Customer me = myProfile(session);
        String text = Validator.text(content, "Feedback", 5, 500);
        if (productId != null && productDao.findById(productId) == null)
            throw new ValidationException("Product #" + productId + " does not exist.");
        Feedback f = new Feedback();
        f.setSubmitter(me.getName());
        f.setFeedbackTime(LocalDateTime.now().withNano(0));
        f.setContent(text);
        f.setProductId(productId);
        f.setStatus(FeedbackStatus.PENDING);
        return feedbackDao.insert(f);
    }

    // ---------- helpers ----------

    private Customer validated(Customer in, int ownId) {
        Customer c = new Customer();
        c.setName(Validator.text(in.getName(), "Name", 2, 60));
        c.setContact(Validator.contact(in.getContact()));
        if (customerDao.contactExists(c.getContact(), ownId))
            throw new ValidationException("Another customer already has contact " + c.getContact() + ".");
        c.setAddress(Validator.text(in.getAddress(), "Address", 1, 200));
        c.setCredit(Validator.credit(String.valueOf(in.getCredit())));
        c.setProductIds(Validator.productIds(in.getProductIds()));
        for (Integer id : c.productIdList())
            if (productDao.findById(id) == null) throw new ValidationException("Product #" + id + " does not exist.");
        if (in.getConsumptionTime() != null && in.getConsumptionTime().isAfter(LocalDateTime.now()))
            throw new ValidationException("Consumption time cannot be in the future.");
        c.setConsumptionTime(in.getConsumptionTime());
        if (in.getOwnerEmployeeId() != null && employeeDao.findById(in.getOwnerEmployeeId()) == null)
            throw new ValidationException("Employee #" + in.getOwnerEmployeeId() + " does not exist.");
        c.setOwnerEmployeeId(in.getOwnerEmployeeId());
        if (in.getConsumptionAmount() == null || in.getConsumptionAmount().signum() < 0)
            throw new ValidationException("Consumption amount cannot be negative.");
        c.setConsumptionAmount(in.getConsumptionAmount());
        return c;
    }

    /** Looks up the products in productIds; counts them per product type with a TreeMap (sorted). */
    ConsumptionReport report(Customer c) {
        List<Product> products = new ArrayList<>();
        Map<String, Integer> byType = new TreeMap<>();
        for (Integer id : c.productIdList()) {
            Product p = productDao.findById(id);
            if (p == null) continue;
            products.add(p);
            byType.merge(p.getProductType(), 1, Integer::sum);
        }
        return new ConsumptionReport(c, products, byType);
    }
}
