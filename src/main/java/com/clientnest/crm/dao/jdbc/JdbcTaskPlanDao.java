package com.clientnest.crm.dao.jdbc;

import com.clientnest.crm.dao.ConnectionFactory;
import com.clientnest.crm.dao.TaskPlanDao;
import com.clientnest.crm.model.PlanStatus;
import com.clientnest.crm.model.TaskPlan;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class JdbcTaskPlanDao extends JdbcSupport implements TaskPlanDao {
    private static final String SELECT = "SELECT plan_id, employee_id, customer_name, planned_profit, planned_time, "
            + "completed_as_planned, implementation FROM task_plan ";

    public JdbcTaskPlanDao(ConnectionFactory factory) { super(factory); }

    @Override
    public List<TaskPlan> findByEmployee(int employeeId) {
        return query(SELECT + "WHERE employee_id = ? ORDER BY planned_time, plan_id", JdbcTaskPlanDao::map, employeeId);
    }

    @Override
    public TaskPlan findById(int planId) {
        return queryOne(SELECT + "WHERE plan_id = ?", JdbcTaskPlanDao::map, planId);
    }

    @Override
    public boolean updateProgress(int planId, PlanStatus implementation, boolean completedAsPlanned) {
        return update("UPDATE task_plan SET implementation = ?, completed_as_planned = ? WHERE plan_id = ?",
                implementation.name(), completedAsPlanned ? 1 : 0, planId) == 1;
    }

    static TaskPlan map(ResultSet rs) throws SQLException {
        TaskPlan t = new TaskPlan();
        t.setPlanId(rs.getInt("plan_id"));
        t.setEmployeeId(rs.getInt("employee_id"));
        t.setCustomerName(rs.getString("customer_name"));
        t.setPlannedProfit(rs.getBigDecimal("planned_profit"));
        t.setPlannedTime(rs.getDate("planned_time").toLocalDate());
        t.setCompletedAsPlanned(rs.getInt("completed_as_planned") == 1);
        t.setImplementation(PlanStatus.valueOf(rs.getString("implementation")));
        return t;
    }
}
