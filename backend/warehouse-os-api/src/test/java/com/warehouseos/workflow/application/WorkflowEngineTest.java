package com.warehouseos.workflow.application;

import com.warehouseos.shared.api.WosErrorCode;
import com.warehouseos.shared.api.WosException;
import com.warehouseos.shared.domain.DomainPrimitives.TenantId;
import com.warehouseos.shared.security.ExecutionContext;
import com.warehouseos.shared.security.ExecutionContextHolder;
import com.warehouseos.shared.security.TenantScopeGuard;
import com.warehouseos.workflow.domain.ApprovalInstance;
import com.warehouseos.workflow.domain.WorkflowDefinition;
import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WorkflowEngineTest {

    @AfterEach
    void tearDown() {
        ExecutionContextHolder.clear();
    }

    @Test
    void triggersApprovalAboveThresholdAndCompletesBelow() {
        UUID t = UUID.randomUUID();
        ExecutionContextHolder.set(new ExecutionContext(
                new TenantId(t), UUID.randomUUID(), Set.of(), Set.of(), Set.of(), Set.of("workflow:approve"), "c-wfl", "WEB"));

        WorkflowDefinition def = new WorkflowDefinition(
                UUID.randomUUID(), t, "stock_adj_approval", "inventory.adjustment.submitted",
                1, WorkflowDefinition.Status.TESTING, new BigDecimal("10000"), "WAREHOUSE_MANAGER").publish();

        WorkflowEngineService engine = new WorkflowEngineService(new TenantScopeGuard());

        var auto = engine.evaluate(def, "inventory.adjustment.submitted", new BigDecimal("250"));
        assertEquals(WorkflowEngineService.InstanceStatus.COMPLETED, auto.status());
        assertNull(auto.approval());

        var pending = engine.evaluate(def, "inventory.adjustment.submitted", new BigDecimal("12500"));
        assertEquals(WorkflowEngineService.InstanceStatus.WAITING_APPROVAL, pending.status());
        assertNotNull(pending.approval());
        assertEquals(def.id(), pending.workflowVersionId());

        ApprovalInstance approved = engine.decide(pending.approval(), true, "Verified count sheet");
        assertEquals(ApprovalInstance.Status.APPROVED, approved.status());

        WosException dup = assertThrows(WosException.class, () -> engine.decide(approved, false, "Too late"));
        assertEquals(WosErrorCode.WORKFLOW_CONFLICT, dup.getErrorCode());
    }
}
