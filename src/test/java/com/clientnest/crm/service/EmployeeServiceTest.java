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
    private Session me;

    @Before public void setUp() {
        store = InMemoryStore.sample();
        service = new EmployeeService(store.employeeDao, store.taskPlanDao);
        me = store.liWei();
    }

    @Test public void profileAndPlans() {
        assertEquals(Integer.valueOf(10), service.myProfile(me).getTaskPlanId());
        assertEquals(1, service.myPlans(me).size());
    }

    @Test public void doneBeforePlannedTimeIsCompletedAsPlanned() {
        TaskPlan p = service.updatePlanProgress(me, 10, PlanStatus.DONE, LocalDate.of(2026, 12, 20));
        assertTrue(p.isCompletedAsPlanned());
        assertTrue(store.plans.get(10).isCompletedAsPlanned());
    }

    @Test public void doneAfterPlannedTimeIsNotCompletedAsPlanned() {
        assertFalse(service.updatePlanProgress(me, 10, PlanStatus.DONE, LocalDate.of(2026, 12, 21)).isCompletedAsPlanned());
    }

    @Test public void cannotUpdateSomeoneElsesPlan() {
        store.plans.get(10).setEmployeeId(2);
        assertEquals("Plan #10 is not in your work plan.", message(() -> service.updatePlanProgress(me, 10, PlanStatus.DONE, LocalDate.now())));
    }

    @Test public void sameStatusIsRejected() {
        assertEquals("Plan #10 is already In progress.", message(() -> service.updatePlanProgress(me, 10, PlanStatus.IN_PROGRESS, LocalDate.now())));
    }

    @Test(expected = AccessDeniedException.class) public void customerHasNoWorkPlan() {
        service.myPlans(store.zhang());
    }
}
