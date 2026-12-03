package com.clientnest.crm.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Work (task) plan, as defined by the instructor's data structure:
 * planId, employeeId, customerName, plannedProfit, plannedTime, completedAsPlanned, implementation.
 */
public class TaskPlan {
    private int planId;
    private int employeeId;
    private String customerName;
    private BigDecimal plannedProfit;
    private LocalDate plannedTime;
    private boolean completedAsPlanned;
    private PlanStatus implementation = PlanStatus.NOT_STARTED;

    public int getPlanId() { return planId; }
    public void setPlanId(int planId) { this.planId = planId; }
    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public BigDecimal getPlannedProfit() { return plannedProfit; }
    public void setPlannedProfit(BigDecimal plannedProfit) { this.plannedProfit = plannedProfit; }
    public LocalDate getPlannedTime() { return plannedTime; }
    public void setPlannedTime(LocalDate plannedTime) { this.plannedTime = plannedTime; }
    public boolean isCompletedAsPlanned() { return completedAsPlanned; }
    public void setCompletedAsPlanned(boolean completedAsPlanned) { this.completedAsPlanned = completedAsPlanned; }
    public PlanStatus getImplementation() { return implementation; }
    public void setImplementation(PlanStatus implementation) { this.implementation = implementation; }
}
