package com.clientnest.crm.service;

import static org.junit.Assert.assertEquals;

import com.clientnest.crm.model.EmployeePerformance;
import java.math.BigDecimal;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

public class PerformanceServiceTest {
    private InMemoryStore store;
    private PerformanceService service;

    private static EmployeePerformance row(int id, String name, String sales, int plans, int done, int onPlan, String planned, String achieved) {
        EmployeePerformance p = new EmployeePerformance();
        p.setEmployeeId(id);
        p.setEmployeeName(name);
        p.setSalesAmount(new BigDecimal(sales));
        p.setPlanCount(plans);
        p.setPlansDone(done);
        p.setPlansOnPlan(onPlan);
        p.setPlannedProfit(new BigDecimal(planned));
        p.setAchievedProfit(new BigDecimal(achieved));
        return p;
    }

    @Before public void setUp() {
        store = InMemoryStore.sample();
        store.performance.add(row(1, "Li Wei", "9990", 3, 2, 1, "3500", "2700"));
        store.performance.add(row(2, "Aziza", "18000", 3, 2, 2, "6500", "5500"));
        store.performance.add(row(3, "Chen", "9990", 2, 2, 2, "700", "700"));
        store.performance.add(row(4, "Bobur", "0", 0, 0, 0, "0", "0"));
        service = new PerformanceService(store.performanceDao);
    }

    @Test public void rankedBySalesThenCompletion() {
        List<EmployeePerformance> r = service.report(store.login("admin", "admin123"));
        assertEquals("Aziza", r.get(0).getEmployeeName());
        assertEquals("Chen", r.get(1).getEmployeeName());   // same sales as Li Wei, 100% > 67% completion
        assertEquals("Li Wei", r.get(2).getEmployeeName());
        assertEquals(4, r.get(3).getRank());
    }

    @Test public void rates() {
        EmployeePerformance p = row(1, "x", "0", 3, 2, 1, "3500", "2700");
        assertEquals(67, p.getCompletionRate());
        assertEquals(50, p.getOnPlanRate());
        assertEquals(77, p.getProfitRate());
        EmployeePerformance empty = row(2, "y", "0", 0, 0, 0, "0", "0");
        assertEquals(0, empty.getCompletionRate());
        assertEquals(0, empty.getProfitRate());
    }

    @Test public void totals() {
        BigDecimal[] t = PerformanceService.totals(store.performance);
        assertEquals(new BigDecimal("37980"), t[0]);
        assertEquals(new BigDecimal("10700"), t[1]);
        assertEquals(new BigDecimal("8900"), t[2]);
    }

    @Test public void employeeSeesOwnRank() {
        assertEquals(3, service.myPerformance(store.login("liwei", "liwei123")).getRank());
    }

    @Test(expected = AccessDeniedException.class) public void employeeCannotSeeWholeReport() {
        service.report(store.login("liwei", "liwei123"));
    }
}
