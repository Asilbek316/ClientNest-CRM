package com.clientnest.crm.ui;

import com.clientnest.crm.model.Employee;
import com.clientnest.crm.model.EmployeePerformance;
import com.clientnest.crm.model.PlanStatus;
import com.clientnest.crm.model.TaskPlan;
import com.clientnest.crm.service.EmployeeService;
import com.clientnest.crm.service.PerformanceService;
import com.clientnest.crm.service.Session;
import java.time.LocalDate;
import java.util.List;

/** Employee: own information, performance, work plan and plan progress. */
public class EmployeeMenu extends RoleMenu {
    private final EmployeeService employees;
    private final PerformanceService performance;

    public EmployeeMenu(ConsoleIO io, Session session, EmployeeService employees, PerformanceService performance) {
        super(io, session);
        this.employees = employees;
        this.performance = performance;
    }

    @Override protected String title() { return "Employee"; }

    @Override
    protected String[] options() {
        return new String[] {"View my basic information", "View my performance", "View my work plan", "Update plan progress"};
    }

    @Override
    protected void handle(int choice) {
        switch (choice) {
            case 1: profile(); break;
            case 2: myPerformance(); break;
            case 3: printPlans(employees.myPlans(session)); break;
            case 4: updateProgress(); break;
            default: break;
        }
    }

    private void profile() {
        io.title("My basic information");
        Employee e = employees.myProfile(session);
        io.println("Employee ID   : " + e.getEmployeeId());
        io.println("Name          : " + e.getName());
        io.println("Department    : " + e.getDepartment());
        io.println("Employee type : " + e.getEmployeeType());
        io.println("Current plan  : " + (e.getTaskPlanId() == null ? "-" : "#" + e.getTaskPlanId()));
        io.println("Product       : " + (e.getProductId() == null ? "-" : "#" + e.getProductId() + " " + e.getProductName()));
        io.println("Salary        : " + ConsoleIO.money(e.getSalary()));
    }

    private void myPerformance() {
        io.title("My performance");
        EmployeePerformance p = performance.myPerformance(session);
        io.println("Rank in team        : " + p.getRank() + " of " + performance.teamSize());
        io.println("My customers        : " + p.getCustomerCount());
        io.println("Sales to customers  : " + ConsoleIO.money(p.getSalesAmount()));
        io.println("Plans done          : " + p.getPlansDone() + " of " + p.getPlanCount() + " (" + p.getCompletionRate() + "%)");
        io.println("Done as planned     : " + p.getPlansOnPlan() + " (" + p.getOnPlanRate() + "% of done plans)");
        io.println("Profit achieved     : " + ConsoleIO.money(p.getAchievedProfit()) + " of planned "
                + ConsoleIO.money(p.getPlannedProfit()) + " (" + p.getProfitRate() + "%)");
    }

    private void printPlans(List<TaskPlan> plans) {
        io.title("My work plan");
        TablePrinter t = new TablePrinter("Plan", "Customer", "Planned profit", "Planned time", "Implementation", "Completed as planned");
        for (TaskPlan p : plans)
            t.row(p.getPlanId(), p.getCustomerName(), ConsoleIO.money(p.getPlannedProfit()), p.getPlannedTime(),
                    p.getImplementation().getLabel(), p.getImplementation() == PlanStatus.DONE ? (p.isCompletedAsPlanned() ? "yes" : "no (late)") : "-");
        t.print(io);
    }

    private void updateProgress() {
        List<TaskPlan> plans = employees.myPlans(session);
        printPlans(plans);
        if (plans.isEmpty()) return;
        int planId = io.number("Plan ID", 1, Integer.MAX_VALUE);
        PlanStatus[] all = PlanStatus.values();
        for (int i = 0; i < all.length; i++) io.println("  " + (i + 1) + ". " + all[i].getLabel());
        PlanStatus status = all[io.number("New status", 1, all.length) - 1];
        TaskPlan p = employees.updatePlanProgress(session, planId, status, LocalDate.now());
        io.ok("Plan #" + p.getPlanId() + " is now " + p.getImplementation().getLabel()
                + (p.getImplementation() == PlanStatus.DONE ? (p.isCompletedAsPlanned() ? ", completed as planned." : ", completed after the planned time.") : "."));
    }
}
