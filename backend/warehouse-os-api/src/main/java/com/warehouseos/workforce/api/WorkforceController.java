package com.warehouseos.workforce.api;

import com.warehouseos.workforce.application.WorkforceService;
import com.warehouseos.workforce.domain.WorkforceTask;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/workforce/tasks")
@Tag(name = "Workforce", description = "Warehouse task assignment and operator productivity (WOS-WRK-001)")
public class WorkforceController {

    private final WorkforceService workforceService;

    public WorkforceController(WorkforceService workforceService) {
        this.workforceService = workforceService;
    }

    public record AssignRequest(@NotNull WorkforceTask task, @NotNull UUID userId) {}

    public record ProductivityRequest(@NotNull UUID userId, @NotEmpty List<WorkforceTask> tasks) {}

    @PostMapping("/assign")
    @Operation(summary = "Assign a QUEUED warehouse task to an operator")
    public ResponseEntity<WorkforceTask> assign(@Valid @RequestBody AssignRequest req) {
        return ResponseEntity.ok(workforceService.assign(req.task(), req.userId()));
    }

    @PostMapping("/complete")
    @Operation(summary = "Mark an ASSIGNED or IN_PROGRESS warehouse task as COMPLETED")
    public ResponseEntity<WorkforceTask> complete(@Valid @RequestBody WorkforceTask task) {
        return ResponseEntity.ok(workforceService.complete(task));
    }

    @PostMapping("/productivity")
    @Operation(summary = "Summarize operator productivity across completed tasks")
    public ResponseEntity<WorkforceService.OperatorProductivity> productivity(
            @Valid @RequestBody ProductivityRequest req) {
        return ResponseEntity.ok(workforceService.summarizeOperator(req.userId(), req.tasks()));
    }
}
