package com.clientnest.crm.service;

import com.clientnest.crm.dao.CustomerDao;
import com.clientnest.crm.dao.EmployeeDao;
import com.clientnest.crm.dao.FeedbackDao;
import com.clientnest.crm.dao.PerformanceDao;
import com.clientnest.crm.dao.ProductDao;
import com.clientnest.crm.dao.TaskPlanDao;
import com.clientnest.crm.model.Customer;
import com.clientnest.crm.model.Employee;
import com.clientnest.crm.model.EmployeePerformance;
import com.clientnest.crm.model.EmployeeType;
import com.clientnest.crm.model.Feedback;
import com.clientnest.crm.model.PlanStatus;
import com.clientnest.crm.model.Product;
import com.clientnest.crm.model.Role;
import com.clientnest.crm.model.TaskPlan;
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
    static final String ADMIN_HASH = PasswordHasher.hash("admin123");

    final Map<Integer, Product> products = new LinkedHashMap<>();
    final Map<Integer, Customer> customers = new LinkedHashMap<>();
    final Map<Integer, Employee> employees = new LinkedHashMap<>();
    final List<Feedback> feedback = new ArrayList<>();
    final Map<Integer, TaskPlan> plans = new LinkedHashMap<>();
    final List<EmployeePerformance> performance = new ArrayList<>();
    private int nextCustomerId = 100;

    static InMemoryStore sample() {
        InMemoryStore s = new InMemoryStore();
        s.products.put(1, new Product(1, "CRM License", LocalDate.of(2026, 1, 1), "Software", new BigDecimal("2400.00")));
        s.products.put(2, new Product(2, "Scanner", LocalDate.of(2025, 11, 1), "Hardware", new BigDecimal("350.00")));
        s.products.put(3, new Product(3, "Printer", LocalDate.of(2025, 12, 1), "Hardware", new BigDecimal("420.00")));
        Employee e = new Employee();
        e.setEmployeeId(1);
        e.setName("Li Wei");
        e.setDepartment("Sales");
        e.setTaskPlanId(10);
        e.setSalary(new BigDecimal("8500"));
        e.setEmployeeType(EmployeeType.SALES);
        e.setPasswordHash(PasswordHasher.hash("liwei123"));
        s.employees.put(1, e);
        Customer c = new Customer();
        c.setCustomerId(1);
        c.setName("Zhang Min");
        c.setContact("+8613800000001");
        c.setAddress("Nanjing");
        c.setCredit('A');
        c.setProductIds("1,2,3");
        c.setConsumptionTime(LocalDateTime.of(2026, 9, 12, 14, 0));
        c.setOwnerEmployeeId(1);
        c.setPasswordHash(PasswordHasher.hash("zhang123"));
        c.setConsumptionAmount(new BigDecimal("3170.00"));
        s.customers.put(1, c);
        TaskPlan t = new TaskPlan();
        t.setPlanId(10);
        t.setEmployeeId(1);
        t.setCustomerName("Zhang Min");
        t.setPlannedProfit(new BigDecimal("1000"));
        t.setPlannedTime(LocalDate.of(2026, 12, 20));
        t.setImplementation(PlanStatus.IN_PROGRESS);
        s.plans.put(10, t);
        return s;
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
        @Override public int insert(Customer customer) {
            int id = nextCustomerId++;
            customer.setCustomerId(id);
            customers.put(id, customer);
            return id;
        }
        @Override public boolean update(Customer customer) {
            Customer old = customers.get(customer.getCustomerId());
            if (old == null) return false;
            customer.setPasswordHash(old.getPasswordHash());
            customers.put(customer.getCustomerId(), customer);
            return true;
        }
        @Override public boolean delete(int customerId) { return customers.remove(customerId) != null; }
        @Override public Customer findById(int customerId) { return customers.get(customerId); }
        @Override public List<Customer> findAll() { return new ArrayList<>(customers.values()); }
        @Override public List<Customer> search(String keyword) {
            List<Customer> r = new ArrayList<>();
            for (Customer c : customers.values()) if (c.getName().toLowerCase().contains(keyword.toLowerCase())) r.add(c);
            return r;
        }
        @Override public boolean contactExists(String contact, int excludeCustomerId) {
            for (Customer c : customers.values()) if (c.getContact().equals(contact) && c.getCustomerId() != excludeCustomerId) return true;
            return false;
        }
        @Override public boolean updatePassword(int customerId, String passwordHash) {
            customers.get(customerId).setPasswordHash(passwordHash);
            return true;
        }
    };

    final EmployeeDao employeeDao = new EmployeeDao() {
        @Override public Employee findById(int employeeId) { return employees.get(employeeId); }
        @Override public List<Employee> findAll() { return new ArrayList<>(employees.values()); }
    };

    final FeedbackDao feedbackDao = f -> {
        feedback.add(f);
        f.setFeedbackId(feedback.size());
        return f.getFeedbackId();
    };

    final TaskPlanDao taskPlanDao = new TaskPlanDao() {
        @Override public List<TaskPlan> findByEmployee(int employeeId) {
            List<TaskPlan> r = new ArrayList<>();
            for (TaskPlan t : plans.values()) if (t.getEmployeeId() == employeeId) r.add(t);
            return r;
        }
        @Override public TaskPlan findById(int planId) { return plans.get(planId); }
        @Override public boolean updateProgress(int planId, PlanStatus status, boolean completedAsPlanned) {
            TaskPlan t = plans.get(planId);
            t.setImplementation(status);
            t.setCompletedAsPlanned(completedAsPlanned);
            return true;
        }
    };

    final PerformanceDao performanceDao = () -> new ArrayList<>(performance);

    AuthService auth() { return new AuthService(employeeDao, customerDao, "admin", ADMIN_HASH); }

    Session login(Role role, String id, String password) { return auth().login(role, id, password); }

    Session admin() { return login(Role.ADMIN, "admin", "admin123"); }
    Session liWei() { return login(Role.EMPLOYEE, "1", "liwei123"); }
    Session zhang() { return login(Role.CUSTOMER, "1", "zhang123"); }
}
