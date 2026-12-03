package com.clientnest.crm.service;

import com.clientnest.crm.dao.AccountDao;
import com.clientnest.crm.dao.CustomerDao;
import com.clientnest.crm.dao.EmployeeDao;
import com.clientnest.crm.dao.FeedbackDao;
import com.clientnest.crm.dao.ProductDao;
import com.clientnest.crm.dao.PurchaseDao;
import com.clientnest.crm.model.ConsumptionReport;
import com.clientnest.crm.model.Customer;
import com.clientnest.crm.model.Feedback;
import com.clientnest.crm.model.FeedbackStatus;
import com.clientnest.crm.model.Purchase;
import com.clientnest.crm.model.Role;
import com.clientnest.crm.model.UserAccount;
import com.clientnest.crm.util.PasswordHasher;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Customer management (administrator) and the customer's own functions
 * (profile, consumption, feedback).
 */
public class CustomerService {
    private final CustomerDao customerDao;
    private final EmployeeDao employeeDao;
    private final PurchaseDao purchaseDao;
    private final FeedbackDao feedbackDao;
    private final ProductDao productDao;
    private final AccountDao accountDao;

    public CustomerService(CustomerDao customerDao, EmployeeDao employeeDao, PurchaseDao purchaseDao,
                           FeedbackDao feedbackDao, ProductDao productDao, AccountDao accountDao) {
        this.customerDao = customerDao;
        this.employeeDao = employeeDao;
        this.purchaseDao = purchaseDao;
        this.feedbackDao = feedbackDao;
        this.productDao = productDao;
        this.accountDao = accountDao;
    }

    // ---------- administrator ----------

    /** Adds a customer together with the customer's login account. Returns the new customer ID. */
    public int addCustomer(Session session, Customer input, String username, String password) {
        session.require(Role.ADMIN);
        Customer c = validated(input, 0);
        String user = Validator.username(username);
        Validator.password(password);
        if (accountDao.findByUsername(user) != null) throw new ValidationException("Username '" + user + "' is already taken.");
        return customerDao.insert(c, new UserAccount(user, PasswordHasher.hash(password), Role.CUSTOMER, null, null));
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

    /** Query basic customer information by ID, name, phone, e-mail or address. Empty keyword = all. */
    public List<Customer> searchCustomers(Session session, String keyword) {
        session.require(Role.ADMIN);
        return keyword == null || keyword.trim().isEmpty() ? customerDao.findAll() : customerDao.search(keyword);
    }

    /** Query the products purchased by a customer. */
    public ConsumptionReport purchasedProducts(Session session, int customerId) {
        getCustomer(session, customerId);
        return report(purchaseDao.findByCustomer(customerId));
    }

    // ---------- customer ----------

    public Customer myProfile(Session session) {
        Customer c = customerDao.findById(session.customerId());
        if (c == null) throw new ValidationException("Your customer record no longer exists.");
        return c;
    }

    public ConsumptionReport myConsumption(Session session) {
        return report(purchaseDao.findByCustomer(session.customerId()));
    }

    /** Submits service feedback; productId may be null when it is about the service in general. */
    public int submitFeedback(Session session, Integer productId, String content) {
        Customer me = myProfile(session);
        String text = Validator.text(content, "Feedback", 5, 500);
        if (productId != null && productDao.findById(productId) == null)
            throw new ValidationException("Product #" + productId + " does not exist.");
        Feedback f = new Feedback();
        f.setCustomerId(me.getCustomerId());
        f.setSubmitterName(me.getName());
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
        c.setPhone(Validator.phone(in.getPhone()));
        if (customerDao.phoneExists(c.getPhone(), ownId)) throw new ValidationException("Another customer already has phone " + c.getPhone() + ".");
        c.setEmail(Validator.email(in.getEmail()));
        c.setAddress(Validator.text(in.getAddress(), "Address", 1, 200));
        c.setCreditRating(Validator.creditRating(String.valueOf(in.getCreditRating())));
        if (in.getContactId() != null && employeeDao.findById(in.getContactId()) == null)
            throw new ValidationException("Employee #" + in.getContactId() + " does not exist.");
        c.setContactId(in.getContactId());
        return c;
    }

    /** Builds totals with a TreeMap so product types are listed alphabetically. */
    static ConsumptionReport report(List<Purchase> purchases) {
        BigDecimal total = BigDecimal.ZERO;
        int quantity = 0;
        Map<String, BigDecimal> byType = new TreeMap<>();
        for (Purchase p : purchases) {
            total = total.add(p.getAmount());
            quantity += p.getQuantity();
            byType.merge(p.getProductType(), p.getAmount(), BigDecimal::add);
        }
        return new ConsumptionReport(purchases, total, quantity, byType);
    }
}
