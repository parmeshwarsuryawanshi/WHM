package com.warehouseos.workforce.application;

import com.warehouseos.shared.api.WosErrorCode;
import com.warehouseos.shared.api.WosException;
import com.warehouseos.shared.domain.DomainPrimitives.WarehouseId;
import com.warehouseos.shared.security.TenantScopeGuard;
import com.warehouseos.workforce.domain.WorkforceTask;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class WorkforceService {

    public record OperatorProductivity(UUID userId, long completedTasks, BigDecimal totalUnits, double avgSecondsPerTask) {}

    private final TenantScopeGuard scopeGuard;

    public WorkforceService(TenantScopeGuard scopeGuard) {
        this.scopeGuard = scopeGuard;
    }

    public WorkforceTask assign(WorkforceTask task, UUID userId) {
        UUID tenantId = scopeGuard.requireTenant().value();
        if (!tenantId.equals(task.tenantId())) {
            throw new WosException(WosErrorCode.TENANT_FORBIDDEN, "Cross-tenant task assignment rejected.");
        }
        scopeGuard.assertWarehouseAccess(new WarehouseId(task.warehouseId()));
        if (task.status() != WorkforceTask.Status.QUEUED) {
            throw new WosException(WosErrorCode.WORKFLOW_CONFLICT, "Only QUEUED tasks can be assigned.");
        }
        return new WorkforceTask(
                task.id(), task.tenantId(), task.warehouseId(), task.taskType(), task.referenceId(),
                userId, task.units(), WorkforceTask.Status.ASSIGNED, Instant.now(), null);
    }

    public WorkforceTask complete(WorkforceTask task) {
        scopeGuard.requireTenant();
        scopeGuard.assertWarehouseAccess(new WarehouseId(task.warehouseId()));
        if (task.status() != WorkforceTask.Status.ASSIGNED && task.status() != WorkforceTask.Status.IN_PROGRESS) {
            throw new WosException(WosErrorCode.WORKFLOW_CONFLICT, "Task must be ASSIGNED or IN_PROGRESS to complete.");
        }
        return new WorkforceTask(
                task.id(), task.tenantId(), task.warehouseId(), task.taskType(), task.referenceId(),
                task.assignedUserId(), task.units(), WorkforceTask.Status.COMPLETED, task.assignedAt(), Instant.now());
    }

    public OperatorProductivity summarizeOperator(UUID userId, List<WorkforceTask> tasks) {
        List<WorkforceTask> completed = tasks.stream()
                .filter(t -> userId.equals(t.assignedUserId()) && t.status() == WorkforceTask.Status.COMPLETED)
                .toList();
        BigDecimal totalUnits = completed.stream()
                .map(WorkforceTask::units)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(6, RoundingMode.HALF_UP);
        double avgSeconds = completed.isEmpty() ? 0.0 : completed.stream()
                .filter(t -> t.assignedAt() != null && t.completedAt() != null)
                .mapToLong(t -> Math.max(0, Duration.between(t.assignedAt(), t.completedAt()).toSeconds()))
                .average().orElse(0.0);
        return new OperatorProductivity(userId, completed.size(), totalUnits, avgSeconds);
    }
}
