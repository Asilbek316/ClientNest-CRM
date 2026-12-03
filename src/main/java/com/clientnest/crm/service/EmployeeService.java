package com.clientnest.crm.service;

import com.clientnest.crm.dao.EmployeeDao;
import com.clientnest.crm.dao.TaskPlanDao;
import com.clientnest.crm.model.Employee;
import com.clientnest.crm.model.PlanStatus;
import com.clientnest.crm.model.TaskPlan;
import java.time.LocalDate;
import java.util.List;

/** The employee's own functions: basic information, work plan and plan progress. */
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

    /** All work plans assigned to the employee (TaskPlan.employeeId). */
    public List<TaskPlan> myPlans(Session session) {
        return taskPlanDao.findByEmployee(session.employeeId());
    }

    /**
     * Updates the implementation status of one of the employee's own plans.
     * "Completed as planned" is set automatically: DONE on or before the planned time.
     */
    public TaskPlan updatePlanProgress(Session session, int planId, PlanStatus status, LocalDate today) {
        int me = session.employeeId();
        TaskPlan plan = taskPlanDao.findById(planId);
        if (plan == null || plan.getEmployeeId() != me) throw new ValidationException("Plan #" + planId + " is not in your work plan.");
        if (status == null) throw new ValidationException("Choose a status.");
        if (plan.getImplementation() == status) throw new ValidationException("Plan #" + planId + " is already " + status.getLabel() + ".");
        boolean onPlan = status == PlanStatus.DONE && !today.isAfter(plan.getPlannedTime());
        taskPlanDao.updateProgress(planId, status, onPlan);
        plan.setImplementation(status);
        plan.setCompletedAsPlanned(onPlan);
        return plan;
    }
}
