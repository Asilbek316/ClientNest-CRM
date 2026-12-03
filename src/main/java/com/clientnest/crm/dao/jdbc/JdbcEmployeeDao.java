package com.clientnest.crm.dao.jdbc;

import com.clientnest.crm.dao.ConnectionFactory;
import com.clientnest.crm.dao.EmployeeDao;
import com.clientnest.crm.model.Employee;
import com.clientnest.crm.model.EmployeeType;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class JdbcEmployeeDao extends JdbcSupport implements EmployeeDao {
    private static final String SELECT =
            "SELECT e.employee_id, e.name, e.department, e.product_id, p.product_name, e.task_plan_id, e.salary, "
            + "e.employee_type, e.password_hash FROM employee e LEFT JOIN product p ON p.product_id = e.product_id ";

    public JdbcEmployeeDao(ConnectionFactory factory) { super(factory); }

    @Override
    public Employee findById(int employeeId) {
        return queryOne(SELECT + "WHERE e.employee_id = ?", JdbcEmployeeDao::map, employeeId);
    }

    @Override
    public List<Employee> findAll() {
        return query(SELECT + "ORDER BY e.employee_id", JdbcEmployeeDao::map);
    }

    static Employee map(ResultSet rs) throws SQLException {
        Employee e = new Employee();
        e.setEmployeeId(rs.getInt("employee_id"));
        e.setName(rs.getString("name"));
        e.setDepartment(rs.getString("department"));
        e.setProductId(nullableInt(rs, "product_id"));
        e.setProductName(rs.getString("product_name"));
        e.setTaskPlanId(nullableInt(rs, "task_plan_id"));
        e.setSalary(rs.getBigDecimal("salary"));
        e.setEmployeeType(EmployeeType.valueOf(rs.getString("employee_type")));
        e.setPasswordHash(rs.getString("password_hash"));
        return e;
    }
}
