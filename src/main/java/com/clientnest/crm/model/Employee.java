package com.clientnest.crm.model;

import java.math.BigDecimal;

/** A company employee. productId is the product the employee is responsible for (may be null). */
public class Employee {
    private int employeeId;
    private String name;
    private String department;
    private Integer productId;
    private String productName;
    private BigDecimal salary;
    private EmployeeType employeeType;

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
    public BigDecimal getSalary() { return salary; }
    public void setSalary(BigDecimal salary) { this.salary = salary; }
    public EmployeeType getEmployeeType() { return employeeType; }
    public void setEmployeeType(EmployeeType employeeType) { this.employeeType = employeeType; }

    @Override
    public String toString() { return "#" + employeeId + " " + name; }
}
