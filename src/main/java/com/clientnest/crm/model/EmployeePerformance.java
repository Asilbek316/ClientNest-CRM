package com.clientnest.crm.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Performance figures of one employee, calculated from work plans and from the accumulated consumption of the
 * customers the employee looks after.
 */
public class EmployeePerformance {
    private int employeeId;
    private String employeeName;
    private String department;
    private int customerCount;
    private BigDecimal salesAmount = BigDecimal.ZERO;
    private int planCount;
    private int plansDone;
    private int plansOnPlan;
    private BigDecimal plannedProfit = BigDecimal.ZERO;
    private BigDecimal achievedProfit = BigDecimal.ZERO;
    private int rank;

    /** Share of plans that are done, 0-100. */
    public int getCompletionRate() {
        return planCount == 0 ? 0 : Math.round(plansDone * 100f / planCount);
    }

    /** Share of done plans that were completed as planned (on time), 0-100. */
    public int getOnPlanRate() {
        return plansDone == 0 ? 0 : Math.round(plansOnPlan * 100f / plansDone);
    }

    /** Achieved profit as a percentage of planned profit, 0-100+. */
    public int getProfitRate() {
        if (plannedProfit.signum() == 0) return 0;
        return achievedProfit.multiply(BigDecimal.valueOf(100)).divide(plannedProfit, 0, RoundingMode.HALF_UP).intValue();
    }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public int getCustomerCount() { return customerCount; }
    public void setCustomerCount(int customerCount) { this.customerCount = customerCount; }
    public BigDecimal getSalesAmount() { return salesAmount; }
    public void setSalesAmount(BigDecimal salesAmount) { this.salesAmount = salesAmount; }
    public int getPlanCount() { return planCount; }
    public void setPlanCount(int planCount) { this.planCount = planCount; }
    public int getPlansDone() { return plansDone; }
    public void setPlansDone(int plansDone) { this.plansDone = plansDone; }
    public int getPlansOnPlan() { return plansOnPlan; }
    public void setPlansOnPlan(int plansOnPlan) { this.plansOnPlan = plansOnPlan; }
    public BigDecimal getPlannedProfit() { return plannedProfit; }
    public void setPlannedProfit(BigDecimal plannedProfit) { this.plannedProfit = plannedProfit; }
    public BigDecimal getAchievedProfit() { return achievedProfit; }
    public void setAchievedProfit(BigDecimal achievedProfit) { this.achievedProfit = achievedProfit; }
    public int getRank() { return rank; }
    public void setRank(int rank) { this.rank = rank; }
}
