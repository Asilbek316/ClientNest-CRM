package com.clientnest.crm.service;

import static com.clientnest.crm.service.AuthServiceTest.message;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.clientnest.crm.model.PlanStatus;
import com.clientnest.crm.model.TaskPlan;
import java.time.LocalDate;
import org.junit.Before;
import org.junit.Test;

public class EmployeeServiceTest {
    private InMemoryStore store;
    private EmployeeService service;
    private Session liwei;

    @Before public void setUp() {
        store = InMemoryStore.sample();
        service = new EmployeeService(store.employeeDao, store.taskPlanDao);
        liwei = store.login("liwei", "liwei123");
    }

    @Test public void profileAndPlans() {
        assertEquals("Li Wei", service.myProfile(liwei).getName());
        assertEquals(1, service.myPlans(liwei).size());
    }

    @Test public void doneBeforePlannedTimeIsOnPlan() {
        TaskPlan p = service.updatePlanProgress(liwei, 10, PlanStatus.DONE, LocalDate.of(2026, 12, 20));
        assertTrue(p.isCompletedOnPlan());
        assertEquals(PlanStatus.DONE, store.plans.get(10).getStatus());
    }

    @Test public void doneAfterPlannedTimeIsLate() {
        assertFalse(service.updatePlanProgress(liwei, 10, PlanStatus.DONE, LocalDate.of(2026, 12, 21)).isCompletedOnPlan());
    }

    @Test public void cannotUpdateSomeoneElsesPlan() {
        store.plans.get(10).setContactId(2);
        assertEquals("Plan #10 is not in your work plan.", message(() -> service.updatePlanProgress(liwei, 10, PlanStatus.DONE, LocalDate.now())));
    }

    @Test public void sameStatusIsRejected() {
        assertEquals("Plan #10 is already In progress.",
                message(() -> service.updatePlanProgress(liwei, 10, PlanStatus.IN_PROGRESS, LocalDate.now())));
    }

    @Test(expected = AccessDeniedException.class) public void customerHasNoWorkPlan() {
        service.myPlans(store.login("zhangmin", "zhang123"));
    }
}
