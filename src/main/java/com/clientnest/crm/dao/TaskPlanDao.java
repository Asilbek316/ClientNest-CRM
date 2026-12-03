package com.clientnest.crm.dao;

import com.clientnest.crm.model.PlanStatus;
import com.clientnest.crm.model.TaskPlan;
import java.util.List;

public interface TaskPlanDao {
    List<TaskPlan> findByEmployee(int employeeId);
    TaskPlan findById(int planId);
    boolean updateProgress(int planId, PlanStatus implementation, boolean completedAsPlanned);
}
