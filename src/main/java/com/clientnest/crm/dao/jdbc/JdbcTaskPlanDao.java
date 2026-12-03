package com.clientnest.crm.dao.jdbc;

import com.clientnest.crm.dao.ConnectionFactory;
import com.clientnest.crm.dao.TaskPlanDao;
import com.clientnest.crm.model.PlanStatus;
import com.clientnest.crm.model.TaskPlan;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class JdbcTaskPlanDao extends JdbcSupport implements TaskPlanDao {
    private static final String SELECT = "SELECT plan_id, contact_id, customer_id, customer_name, planned_profit, planned_time, "
            + "completed_on_plan, status FROM task_plan ";

    public JdbcTaskPlanDao(ConnectionFactory factory) { super(factory); }

    @Override
    public List<TaskPlan> findByEmployee(int employeeId) {
        return query(SELECT + "WHERE contact_id = ? ORDER BY planned_time, plan_id", JdbcTaskPlanDao::map, employeeId);
    }

    @Override
    public TaskPlan findById(int planId) {
        return queryOne(SELECT + "WHERE plan_id = ?", JdbcTaskPlanDao::map, planId);
    }

    @Override
    public boolean updateProgress(int planId, PlanStatus status, boolean completedOnPlan) {
        return update("UPDATE task_plan SET status = ?, completed_on_plan = ? WHERE plan_id = ?",
                status.name(), completedOnPlan ? 1 : 0, planId) == 1;
    }

    static TaskPlan map(ResultSet rs) throws SQLException {
        TaskPlan t = new TaskPlan();
        t.setPlanId(rs.getInt("plan_id"));
        t.setContactId(rs.getInt("contact_id"));
        t.setCustomerId(nullableInt(rs, "customer_id"));
        t.setCustomerName(rs.getString("customer_name"));
        t.setPlannedProfit(rs.getBigDecimal("planned_profit"));
        t.setPlannedTime(rs.getDate("planned_time").toLocalDate());
        t.setCompletedOnPlan(rs.getInt("completed_on_plan") == 1);
        t.setStatus(PlanStatus.valueOf(rs.getString("status")));
        return t;
    }
}
