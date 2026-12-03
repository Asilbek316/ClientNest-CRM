package com.clientnest.crm.model;

import java.math.BigDecimal;

/**
 * Employee, as defined by the instructor's data structure:
 * employeeId, name, department, productId, taskPlanId, salary, employeeType, passwordHash.
 */
public class Employee {
    private int employeeId;
    private String name;
    private String department;
    private Integer productId;
    private String productName;
    /** The employee's current work plan. */
    private Integer taskPlanId;
    private BigDecimal salary;
    private EmployeeType employeeType;
    private String passwordHash;

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public Integer getTaskPlanId() { return taskPlanId; }
    public void setTaskPlanId(Integer taskPlanId) { this.taskPlanId = taskPlanId; }
    public BigDecimal getSalary() { return salary; }
    public void setSalary(BigDecimal salary) { this.salary = salary; }
    public EmployeeType getEmployeeType() { return employeeType; }
    public void setEmployeeType(EmployeeType employeeType) { this.employeeType = employeeType; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    @Override
    public String toString() { return "#" + employeeId + " " + name; }
}
