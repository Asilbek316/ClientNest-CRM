package com.clientnest.crm.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** A work (task) plan assigned to an employee (contactId). */
public class TaskPlan {
    private int planId;
    private int contactId;
    private Integer customerId;
    private String customerName;
    private BigDecimal plannedProfit;
    private LocalDate plannedTime;
    private boolean completedOnPlan;
    private PlanStatus status = PlanStatus.NOT_STARTED;

    public int getPlanId() { return planId; }
    public void setPlanId(int planId) { this.planId = planId; }
    public int getContactId() { return contactId; }
    public void setContactId(int contactId) { this.contactId = contactId; }
    public Integer getCustomerId() { return customerId; }
    public void setCustomerId(Integer customerId) { this.customerId = customerId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public BigDecimal getPlannedProfit() { return plannedProfit; }
    public void setPlannedProfit(BigDecimal plannedProfit) { this.plannedProfit = plannedProfit; }
    public LocalDate getPlannedTime() { return plannedTime; }
    public void setPlannedTime(LocalDate plannedTime) { this.plannedTime = plannedTime; }
    public boolean isCompletedOnPlan() { return completedOnPlan; }
    public void setCompletedOnPlan(boolean completedOnPlan) { this.completedOnPlan = completedOnPlan; }
    public PlanStatus getStatus() { return status; }
    public void setStatus(PlanStatus status) { this.status = status; }
}
