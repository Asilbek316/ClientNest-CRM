package com.clientnest.crm.dao.memory;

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
import com.clientnest.crm.model.TaskPlan;
import com.clientnest.crm.util.PasswordHasher;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * DEMO MODE storage: the same data as sql/seed.sql, kept in memory (HashMaps) instead of MySQL.
 * It implements the same DAO interfaces as the JDBC classes, so the service and UI layers do not
 * know (and do not care) where the data comes from. Changes are lost when the program closes.
 */
public class MemoryStore {
    public static final String ADMIN_USERNAME = "admin";
    public static final String ADMIN_PASSWORD_HASH = PasswordHasher.hash("admin123");

    private final Map<Integer, Product> products = new LinkedHashMap<>();
    private final Map<Integer, Customer> customers = new LinkedHashMap<>();
    private final Map<Integer, Employee> employees = new LinkedHashMap<>();
    private final Map<Integer, TaskPlan> plans = new LinkedHashMap<>();
    private final List<Feedback> feedback = new ArrayList<>();
    private int nextCustomerId = 7;

    public MemoryStore() {
        product(1, "CRM Standard License", "2026-01-15", "Software", "2400.00");
        product(2, "CRM Pro License", "2026-03-01", "Software", "4800.00");
        product(3, "Cloud Storage 1TB", "2026-02-10", "Service", "600.00");
        product(4, "Barcode Scanner X2", "2025-11-20", "Hardware", "350.00");
        product(5, "Receipt Printer P58", "2025-12-05", "Hardware", "420.00");
        product(6, "Annual Support Plan", "2026-01-01", "Service", "900.00");

        employee(1, "Li Wei", "Sales", 1, 3, "8500.00", EmployeeType.SALES, "liwei123");
        employee(2, "Aziza Karimova", "Sales", 2, 6, "9000.00", EmployeeType.SALES, "aziza123");
        employee(3, "Chen Jie", "Customer Service", 6, 8, "7000.00", EmployeeType.SERVICE, "chenjie123");
        employee(4, "Bobur Aliyev", "Sales", 4, 10, "8200.00", EmployeeType.SALES, "bobur123");

        plan(1, 1, "Zhang Min", "1200.00", "2026-09-15", true, PlanStatus.DONE);
        plan(2, 1, "Wang Fang", "1500.00", "2026-10-20", false, PlanStatus.DONE);
        plan(3, 1, "Wang Fang", "800.00", "2026-12-20", false, PlanStatus.IN_PROGRESS);
        plan(4, 2, "Dilnoza Tosheva", "2000.00", "2026-08-01", true, PlanStatus.DONE);
        plan(5, 2, "Liu Yang", "3500.00", "2026-10-15", true, PlanStatus.DONE);
        plan(6, 2, "Liu Yang", "1000.00", "2026-12-28", false, PlanStatus.NOT_STARTED);
        plan(7, 3, "Malika Nazarova", "400.00", "2026-11-30", true, PlanStatus.DONE);
        plan(8, 3, "Zhang Min", "300.00", "2026-12-18", false, PlanStatus.IN_PROGRESS);
        plan(9, 4, "Jasur Rahimov", "1300.00", "2026-10-05", true, PlanStatus.DONE);
        plan(10, 4, "Jasur Rahimov", "900.00", "2026-12-25", false, PlanStatus.NOT_STARTED);

        customer(1, "Zhang Min", "+8613800000001", "Nanjing, Pukou District, 12 Jiangpu Rd", 'A', "1,4,6", "2026-09-12T14:00", 1, "zhang123", "4350.00");
        customer(2, "Dilnoza Tosheva", "+998901112233", "Tashkent, Chilonzor 9-15", 'B', "2,3", "2026-07-21T11:35", 2, "dilnoza123", "6000.00");
        customer(3, "Wang Fang", "+8613800000003", "Nanjing, Gulou District, 88 Zhongshan Rd", 'B', "1,5", "2026-08-02T09:45", 1, "wang123", "5640.00");
        customer(4, "Jasur Rahimov", "+998935554466", "Samarkand, Registon St 4", 'C', "4,5", "2026-09-30T16:12", 4, "jasur123", "3850.00");
        customer(5, "Liu Yang", "liuyang@example.com", "Shanghai, Pudong, 200 Century Ave", 'A', "2,6,3", "2026-11-14T15:20", 2, "liu123", "12000.00");
        customer(6, "Malika Nazarova", "+998977778899", "Bukhara, Navoi St 21", 'D', "6,4", "2026-11-02T10:02", 3, "malika123", "1250.00");
    }

    // ---------- DAO implementations (same interfaces as dao.jdbc) ----------

    public final ProductDao productDao = new ProductDao() {
        @Override public List<Product> findAll() { return new ArrayList<>(products.values()); }
        @Override public Product findById(int productId) { return products.get(productId); }
        @Override public List<Product> search(String keyword) {
            String k = low(keyword);
            List<Product> r = new ArrayList<>();
            for (Product p : products.values()) {
                if (low(p.getProductName()).contains(k) || low(p.getProductType()).contains(k)
                        || String.valueOf(p.getProductId()).equals(keyword.trim())) r.add(p);
            }
            return r;
        }
    };

    public final CustomerDao customerDao = new CustomerDao() {
        @Override public int insert(Customer c) {
            int id = nextCustomerId++;
            c.setCustomerId(id);
            fillOwnerName(c);
            customers.put(id, c);
            return id;
        }
        @Override public boolean update(Customer c) {
            Customer old = customers.get(c.getCustomerId());
            if (old == null) return false;
            if (c.getPasswordHash() == null) c.setPasswordHash(old.getPasswordHash());
            fillOwnerName(c);
            customers.put(c.getCustomerId(), c);
            return true;
        }
        @Override public boolean delete(int customerId) { return customers.remove(customerId) != null; }
        @Override public Customer findById(int customerId) { return customers.get(customerId); }
        @Override public List<Customer> findAll() { return new ArrayList<>(customers.values()); }
        @Override public List<Customer> search(String keyword) {
            String k = low(keyword);
            List<Customer> r = new ArrayList<>();
            for (Customer c : customers.values()) {
                if (low(c.getName()).contains(k) || low(c.getContact()).contains(k) || low(c.getAddress()).contains(k)
                        || String.valueOf(c.getCustomerId()).equals(keyword.trim())) r.add(c);
            }
            return r;
        }
        @Override public boolean contactExists(String contact, int excludeCustomerId) {
            for (Customer c : customers.values()) {
                if (c.getContact().equalsIgnoreCase(contact) && c.getCustomerId() != excludeCustomerId) return true;
            }
            return false;
        }
        @Override public boolean updatePassword(int customerId, String passwordHash) {
            Customer c = customers.get(customerId);
            if (c == null) return false;
            c.setPasswordHash(passwordHash);
            return true;
        }
    };

    public final EmployeeDao employeeDao = new EmployeeDao() {
        @Override public Employee findById(int employeeId) { return employees.get(employeeId); }
        @Override public List<Employee> findAll() { return new ArrayList<>(employees.values()); }
    };

    public final FeedbackDao feedbackDao = f -> {
        feedback.add(f);
        f.setFeedbackId(feedback.size() + 3); // seed.sql already has 3 feedback rows
        return f.getFeedbackId();
    };

    public final TaskPlanDao taskPlanDao = new TaskPlanDao() {
        @Override public List<TaskPlan> findByEmployee(int employeeId) {
            List<TaskPlan> r = new ArrayList<>();
            for (TaskPlan t : plans.values()) if (t.getEmployeeId() == employeeId) r.add(t);
            return r;
        }
        @Override public TaskPlan findById(int planId) { return plans.get(planId); }
        @Override public boolean updateProgress(int planId, PlanStatus status, boolean completedAsPlanned) {
            TaskPlan t = plans.get(planId);
            if (t == null) return false;
            t.setImplementation(status);
            t.setCompletedAsPlanned(completedAsPlanned);
            return true;
        }
    };

    /** Same numbers as the SQL query in JdbcPerformanceDao, calculated in Java. */
    public final PerformanceDao performanceDao = () -> {
        List<EmployeePerformance> list = new ArrayList<>();
        for (Employee e : employees.values()) {
            EmployeePerformance p = new EmployeePerformance();
            p.setEmployeeId(e.getEmployeeId());
            p.setEmployeeName(e.getName());
            p.setDepartment(e.getDepartment());
            int count = 0;
            BigDecimal sales = BigDecimal.ZERO;
            for (Customer c : customers.values()) {
                if (c.getOwnerEmployeeId() != null && c.getOwnerEmployeeId() == e.getEmployeeId()) {
                    count++;
                    sales = sales.add(c.getConsumptionAmount());
                }
            }
            int planCount = 0, done = 0, onPlan = 0;
            BigDecimal planned = BigDecimal.ZERO, achieved = BigDecimal.ZERO;
            for (TaskPlan t : plans.values()) {
                if (t.getEmployeeId() != e.getEmployeeId()) continue;
                planCount++;
                planned = planned.add(t.getPlannedProfit());
                if (t.getImplementation() == PlanStatus.DONE) {
                    done++;
                    achieved = achieved.add(t.getPlannedProfit());
                    if (t.isCompletedAsPlanned()) onPlan++;
                }
            }
            p.setCustomerCount(count);
            p.setSalesAmount(sales);
            p.setPlanCount(planCount);
            p.setPlansDone(done);
            p.setPlansOnPlan(onPlan);
            p.setPlannedProfit(planned);
            p.setAchievedProfit(achieved);
            list.add(p);
        }
        return list;
    };

    // ---------- seed helpers ----------

    private void product(int id, String name, String date, String type, String price) {
        products.put(id, new Product(id, name, LocalDate.parse(date), type, new BigDecimal(price)));
    }

    private void employee(int id, String name, String dept, int productId, int planId, String salary,
                          EmployeeType type, String password) {
        Employee e = new Employee();
        e.setEmployeeId(id);
        e.setName(name);
        e.setDepartment(dept);
        e.setProductId(productId);
        e.setProductName(products.get(productId).getProductName());
        e.setTaskPlanId(planId);
        e.setSalary(new BigDecimal(salary));
        e.setEmployeeType(type);
        e.setPasswordHash(PasswordHasher.hash(password));
        employees.put(id, e);
    }

    private void plan(int id, int employeeId, String customer, String profit, String date, boolean onPlan, PlanStatus st) {
        TaskPlan t = new TaskPlan();
        t.setPlanId(id);
        t.setEmployeeId(employeeId);
        t.setCustomerName(customer);
        t.setPlannedProfit(new BigDecimal(profit));
        t.setPlannedTime(LocalDate.parse(date));
        t.setCompletedAsPlanned(onPlan);
        t.setImplementation(st);
        plans.put(id, t);
    }

    private void customer(int id, String name, String contact, String address, char credit, String productIds,
                          String time, int owner, String password, String amount) {
        Customer c = new Customer();
        c.setCustomerId(id);
        c.setName(name);
        c.setContact(contact);
        c.setAddress(address);
        c.setCredit(credit);
        c.setProductIds(productIds);
        c.setConsumptionTime(LocalDateTime.parse(time));
        c.setOwnerEmployeeId(owner);
        c.setPasswordHash(PasswordHasher.hash(password));
        c.setConsumptionAmount(new BigDecimal(amount));
        fillOwnerName(c);
        customers.put(id, c);
    }

    private void fillOwnerName(Customer c) {
        Employee e = c.getOwnerEmployeeId() == null ? null : employees.get(c.getOwnerEmployeeId());
        c.setOwnerName(e == null ? null : e.getName());
    }

    private static String low(String s) { return s == null ? "" : s.toLowerCase(Locale.ROOT); }
}
