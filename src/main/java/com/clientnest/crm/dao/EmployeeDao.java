package com.clientnest.crm.dao;

import com.clientnest.crm.model.Employee;
import java.util.List;

public interface EmployeeDao {
    Employee findById(int employeeId);
    List<Employee> findAll();
}
