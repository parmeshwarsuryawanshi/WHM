package com.warehouseos.workforce.application;

import com.warehouseos.shared.domain.DomainPrimitives.TenantId;
import com.warehouseos.shared.domain.DomainPrimitives.WarehouseId;
import com.warehouseos.shared.security.ExecutionContext;
import com.warehouseos.shared.security.ExecutionContextHolder;
import com.warehouseos.shared.security.TenantScopeGuard;
import com.warehouseos.workforce.domain.WorkforceTask;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class WorkforceServiceTest {

    @AfterEach
    void tearDown() {
        ExecutionContextHolder.clear();
    }

    @Test
    void assignsCompletesAndSummarizesOperatorProductivity() {
        UUID t = UUID.randomUUID(), w = UUID.randomUUID(), op = UUID.randomUUID();
        ExecutionContextHolder.set(new ExecutionContext(
                new TenantId(t), UUID.randomUUID(), Set.of(), Set.of(new WarehouseId(w)), Set.of(), Set.of(), "c-wrk", "WEB"));

        WorkforceService svc = new WorkforceService(new TenantScopeGuard());
        WorkforceTask queued = new WorkforceTask(
                UUID.randomUUID(), t, w, "PICK", UUID.randomUUID(), null,
                new BigDecimal("42"), WorkforceTask.Status.QUEUED, null, null);
        WorkforceTask assigned = svc.assign(queued, op);
        assertEquals(WorkforceTask.Status.ASSIGNED, assigned.status());
        WorkforceTask completed = svc.complete(assigned);
        assertEquals(WorkforceTask.Status.COMPLETED, completed.status());
        assertNotNull(completed.completedAt());

        var summary = svc.summarizeOperator(op, List.of(completed));
        assertEquals(1, summary.completedTasks());
        assertEquals(new BigDecimal("42.000000"), summary.totalUnits());
    }
}
