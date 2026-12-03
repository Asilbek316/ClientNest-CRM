package com.clientnest.crm.service;

import com.clientnest.crm.dao.PerformanceDao;
import com.clientnest.crm.model.EmployeePerformance;
import com.clientnest.crm.model.Role;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Employee performance: ranked report for the administrator, own figures for an employee. */
public class PerformanceService {
    /** Ranking rule: higher sales first, then higher plan completion rate, then name. */
    public static final Comparator<EmployeePerformance> RANKING =
            Comparator.comparing(EmployeePerformance::getSalesAmount).reversed()
                    .thenComparing(Comparator.comparingInt(EmployeePerformance::getCompletionRate).reversed())
                    .thenComparing(EmployeePerformance::getEmployeeName);

    private final PerformanceDao performanceDao;

    public PerformanceService(PerformanceDao performanceDao) { this.performanceDao = performanceDao; }

    /** Administrator: all employees, ranked. */
    public List<EmployeePerformance> report(Session session) {
        session.require(Role.ADMIN);
        return ranked();
    }

    /** Totals for the whole team: [sales, planned profit, achieved profit]. */
    public static BigDecimal[] totals(List<EmployeePerformance> rows) {
        BigDecimal sales = BigDecimal.ZERO, planned = BigDecimal.ZERO, achieved = BigDecimal.ZERO;
        for (EmployeePerformance p : rows) {
            sales = sales.add(p.getSalesAmount());
            planned = planned.add(p.getPlannedProfit());
            achieved = achieved.add(p.getAchievedProfit());
        }
        return new BigDecimal[] {sales, planned, achieved};
    }

    /** Employee: own performance, including the rank in the team. */
    public EmployeePerformance myPerformance(Session session) {
        int me = session.employeeId();
        for (EmployeePerformance p : ranked()) if (p.getEmployeeId() == me) return p;
        throw new ValidationException("Your employee record no longer exists.");
    }

    public int teamSize() { return performanceDao.loadAll().size(); }

    private List<EmployeePerformance> ranked() {
        List<EmployeePerformance> rows = new ArrayList<>(performanceDao.loadAll());
        rows.sort(RANKING);
        for (int i = 0; i < rows.size(); i++) rows.get(i).setRank(i + 1);
        return rows;
    }
}
