package com.clientnest.crm.service;

import com.clientnest.crm.dao.EmployeeDao;
import com.clientnest.crm.dao.TaskPlanDao;
import com.clientnest.crm.model.Employee;
import com.clientnest.crm.model.PlanStatus;
import com.clientnest.crm.model.TaskPlan;
import java.time.LocalDate;
import java.util.List;

/** The employee's own functions: profile, work plans and plan progress. */
public class EmployeeService {
    private final EmployeeDao employeeDao;
    private final TaskPlanDao taskPlanDao;

    public EmployeeService(EmployeeDao employeeDao, TaskPlanDao taskPlanDao) {
        this.employeeDao = employeeDao;
        this.taskPlanDao = taskPlanDao;
    }

    public Employee myProfile(Session session) {
        Employee e = employeeDao.findById(session.employeeId());
        if (e == null) throw new ValidationException("Your employee record no longer exists.");
        return e;
    }

    public List<TaskPlan> myPlans(Session session) {
        return taskPlanDao.findByEmployee(session.employeeId());
    }

    /**
     * Updates the progress of one of the employee's own plans.
     * "Completed as planned" is set automatically: DONE on or before the planned date.
     */
    public TaskPlan updatePlanProgress(Session session, int planId, PlanStatus status, LocalDate today) {
        int me = session.employeeId();
        TaskPlan plan = taskPlanDao.findById(planId);
        if (plan == null || plan.getContactId() != me) throw new ValidationException("Plan #" + planId + " is not in your work plan.");
        if (status == null) throw new ValidationException("Choose a status.");
        if (plan.getStatus() == status) throw new ValidationException("Plan #" + planId + " is already " + status.getLabel() + ".");
        boolean onPlan = status == PlanStatus.DONE && !today.isAfter(plan.getPlannedTime());
        taskPlanDao.updateProgress(planId, status, onPlan);
        plan.setStatus(status);
        plan.setCompletedOnPlan(onPlan);
        return plan;
    }
}
