package com.clientnest.crm.dao.jdbc;

import com.clientnest.crm.dao.ConnectionFactory;
import com.clientnest.crm.dao.PerformanceDao;
import com.clientnest.crm.model.EmployeePerformance;
import java.util.List;

/** Aggregates performance per employee with one SQL query (sub-queries avoid double counting). */
public class JdbcPerformanceDao extends JdbcSupport implements PerformanceDao {
    private static final String SQL =
            "SELECT e.employee_id, e.name, e.department, "
            + " (SELECT COUNT(*) FROM customer c WHERE c.contact_id = e.employee_id) AS customer_count, "
            + " (SELECT COALESCE(SUM(pu.amount), 0) FROM purchase pu JOIN customer c ON c.customer_id = pu.customer_id "
            + "   WHERE c.contact_id = e.employee_id) AS sales_amount, "
            + " (SELECT COUNT(*) FROM task_plan t WHERE t.contact_id = e.employee_id) AS plan_count, "
            + " (SELECT COUNT(*) FROM task_plan t WHERE t.contact_id = e.employee_id AND t.status = 'DONE') AS plans_done, "
            + " (SELECT COUNT(*) FROM task_plan t WHERE t.contact_id = e.employee_id AND t.status = 'DONE' AND t.completed_on_plan = 1) AS plans_on_plan, "
            + " (SELECT COALESCE(SUM(t.planned_profit), 0) FROM task_plan t WHERE t.contact_id = e.employee_id) AS planned_profit, "
            + " (SELECT COALESCE(SUM(t.planned_profit), 0) FROM task_plan t WHERE t.contact_id = e.employee_id AND t.status = 'DONE') AS achieved_profit "
            + "FROM employee e ORDER BY e.employee_id";

    public JdbcPerformanceDao(ConnectionFactory factory) { super(factory); }

    @Override
    public List<EmployeePerformance> loadAll() {
        return query(SQL, rs -> {
            EmployeePerformance p = new EmployeePerformance();
            p.setEmployeeId(rs.getInt("employee_id"));
            p.setEmployeeName(rs.getString("name"));
            p.setDepartment(rs.getString("department"));
            p.setCustomerCount(rs.getInt("customer_count"));
            p.setSalesAmount(rs.getBigDecimal("sales_amount"));
            p.setPlanCount(rs.getInt("plan_count"));
            p.setPlansDone(rs.getInt("plans_done"));
            p.setPlansOnPlan(rs.getInt("plans_on_plan"));
            p.setPlannedProfit(rs.getBigDecimal("planned_profit"));
            p.setAchievedProfit(rs.getBigDecimal("achieved_profit"));
            return p;
        });
    }
}
