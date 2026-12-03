package com.clientnest.crm.service;

import com.clientnest.crm.dao.AccountDao;
import com.clientnest.crm.dao.CustomerDao;
import com.clientnest.crm.dao.EmployeeDao;
import com.clientnest.crm.dao.FeedbackDao;
import com.clientnest.crm.dao.PerformanceDao;
import com.clientnest.crm.dao.ProductDao;
import com.clientnest.crm.dao.PurchaseDao;
import com.clientnest.crm.dao.TaskPlanDao;
import com.clientnest.crm.model.Customer;
import com.clientnest.crm.model.Employee;
import com.clientnest.crm.model.EmployeePerformance;
import com.clientnest.crm.model.EmployeeType;
import com.clientnest.crm.model.Feedback;
import com.clientnest.crm.model.PlanStatus;
import com.clientnest.crm.model.Product;
import com.clientnest.crm.model.Purchase;
import com.clientnest.crm.model.Role;
import com.clientnest.crm.model.TaskPlan;
import com.clientnest.crm.model.UserAccount;
import com.clientnest.crm.util.PasswordHasher;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** In-memory DAO implementations (HashMaps) so that service rules can be unit-tested without a database. */
class InMemoryStore {
    final Map<Integer, Product> products = new LinkedHashMap<>();
    final Map<Integer, Customer> customers = new LinkedHashMap<>();
    final Map<Integer, Employee> employees = new LinkedHashMap<>();
    final List<Purchase> purchases = new ArrayList<>();
    final List<Feedback> feedback = new ArrayList<>();
    final Map<Integer, TaskPlan> plans = new LinkedHashMap<>();
    final Map<String, UserAccount> accounts = new LinkedHashMap<>();
    final List<EmployeePerformance> performance = new ArrayList<>();
    private int nextCustomerId = 100;

    static InMemoryStore sample() {
        InMemoryStore s = new InMemoryStore();
        s.products.put(1, new Product(1, "CRM License", LocalDate.of(2026, 1, 1), "Software", new BigDecimal("2400.00")));
        s.products.put(2, new Product(2, "Scanner", LocalDate.of(2025, 11, 1), "Hardware", new BigDecimal("350.00")));
        Employee e = new Employee();
        e.setEmployeeId(1);
        e.setName("Li Wei");
        e.setDepartment("Sales");
        e.setSalary(new BigDecimal("8500"));
        e.setEmployeeType(EmployeeType.SALES);
        s.employees.put(1, e);
        Customer c = new Customer();
        c.setCustomerId(1);
        c.setName("Zhang Min");
        c.setPhone("+8613800000001");
        c.setAddress("Nanjing");
        c.setCreditRating('A');
        c.setContactId(1);
        s.customers.put(1, c);
        s.purchases.add(purchase(1, 1, "Software", 1, "2400.00"));
        s.purchases.add(purchase(1, 2, "Hardware", 3, "1050.00"));
        s.purchases.add(purchase(1, 2, "Hardware", 1, "350.00"));
        TaskPlan t = new TaskPlan();
        t.setPlanId(10);
        t.setContactId(1);
        t.setCustomerName("Zhang Min");
        t.setPlannedProfit(new BigDecimal("1000"));
        t.setPlannedTime(LocalDate.of(2026, 12, 20));
        t.setStatus(PlanStatus.IN_PROGRESS);
        s.plans.put(10, t);
        s.accounts.put("admin", new UserAccount("admin", PasswordHasher.hash("admin123"), Role.ADMIN, null, null));
        s.accounts.put("liwei", new UserAccount("liwei", PasswordHasher.hash("liwei123"), Role.EMPLOYEE, 1, null));
        s.accounts.put("zhangmin", new UserAccount("zhangmin", PasswordHasher.hash("zhang123"), Role.CUSTOMER, null, 1));
        return s;
    }

    private static Purchase purchase(int customerId, int productId, String type, int qty, String amount) {
        Purchase p = new Purchase();
        p.setCustomerId(customerId);
        p.setProductId(productId);
        p.setProductType(type);
        p.setQuantity(qty);
        p.setAmount(new BigDecimal(amount));
        p.setConsumptionTime(LocalDateTime.of(2026, 6, 3, 10, 0));
        return p;
    }

    final ProductDao productDao = new ProductDao() {
        @Override public List<Product> findAll() { return new ArrayList<>(products.values()); }
        @Override public List<Product> search(String keyword) {
            List<Product> r = new ArrayList<>();
            for (Product p : products.values()) if (p.getProductName().toLowerCase().contains(keyword.toLowerCase())) r.add(p);
            return r;
        }
        @Override public Product findById(int productId) { return products.get(productId); }
    };

    final CustomerDao customerDao = new CustomerDao() {
        @Override public int insert(Customer customer, UserAccount account) {
            int id = nextCustomerId++;
            customer.setCustomerId(id);
            customers.put(id, customer);
            account.setCustomerId(id);
            accounts.put(account.getUsername(), account);
            return id;
        }
        @Override public boolean update(Customer customer) { return customers.put(customer.getCustomerId(), customer) != null; }
        @Override public boolean delete(int customerId) { return customers.remove(customerId) != null; }
        @Override public Customer findById(int customerId) { return customers.get(customerId); }
        @Override public List<Customer> findAll() { return new ArrayList<>(customers.values()); }
        @Override public List<Customer> search(String keyword) {
            List<Customer> r = new ArrayList<>();
            for (Customer c : customers.values()) if (c.getName().toLowerCase().contains(keyword.toLowerCase())) r.add(c);
            return r;
        }
        @Override public boolean phoneExists(String phone, int excludeCustomerId) {
            for (Customer c : customers.values()) if (c.getPhone().equals(phone) && c.getCustomerId() != excludeCustomerId) return true;
            return false;
        }
    };

    final EmployeeDao employeeDao = new EmployeeDao() {
        @Override public Employee findById(int employeeId) { return employees.get(employeeId); }
        @Override public List<Employee> findAll() { return new ArrayList<>(employees.values()); }
    };

    final PurchaseDao purchaseDao = customerId -> {
        List<Purchase> r = new ArrayList<>();
        for (Purchase p : purchases) if (p.getCustomerId() == customerId) r.add(p);
        return r;
    };

    final FeedbackDao feedbackDao = new FeedbackDao() {
        @Override public int insert(Feedback f) {
            feedback.add(f);
            f.setFeedbackId(feedback.size());
            return f.getFeedbackId();
        }
        @Override public List<Feedback> findByCustomer(int customerId) {
            List<Feedback> r = new ArrayList<>();
            for (Feedback f : feedback) if (f.getCustomerId() != null && f.getCustomerId() == customerId) r.add(f);
            return r;
        }
    };

    final TaskPlanDao taskPlanDao = new TaskPlanDao() {
        @Override public List<TaskPlan> findByEmployee(int employeeId) {
            List<TaskPlan> r = new ArrayList<>();
            for (TaskPlan t : plans.values()) if (t.getContactId() == employeeId) r.add(t);
            return r;
        }
        @Override public TaskPlan findById(int planId) { return plans.get(planId); }
        @Override public boolean updateProgress(int planId, PlanStatus status, boolean completedOnPlan) {
            TaskPlan t = plans.get(planId);
            t.setStatus(status);
            t.setCompletedOnPlan(completedOnPlan);
            return true;
        }
    };

    final AccountDao accountDao = new AccountDao() {
        @Override public UserAccount findByUsername(String username) { return accounts.get(username); }
        @Override public boolean updatePassword(String username, String passwordHash) {
            accounts.get(username).setPasswordHash(passwordHash);
            return true;
        }
    };

    final PerformanceDao performanceDao = () -> new ArrayList<>(performance);

    Session login(String username, String password) { return new AuthService(accountDao).login(username, password); }
}
