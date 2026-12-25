package com.warehouseos.workflow.api;

import com.warehouseos.workflow.application.WorkflowEngineService;
import com.warehouseos.workflow.domain.ApprovalInstance;
import com.warehouseos.workflow.domain.WorkflowDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/workflows")
@Tag(name = "Workflows & Approvals", description = "Workflow evaluation and approval decisions (WOS-WFL-001/002)")
public class WorkflowController {

    private final WorkflowEngineService workflowEngineService;

    public WorkflowController(WorkflowEngineService workflowEngineService) {
        this.workflowEngineService = workflowEngineService;
    }

    public record EvaluateRequest(
            @NotNull WorkflowDefinition definition,
            @NotBlank String eventType,
            BigDecimal quantity
    ) {}

    public record ApprovalDecisionRequest(
            @NotNull ApprovalInstance approval,
            boolean approve,
            String comment
    ) {}

    @PostMapping("/evaluate")
    @Operation(summary = "Evaluate a published workflow definition against an incoming event")
    public WorkflowEngineService.ExecutionOutcome evaluate(@Valid @RequestBody EvaluateRequest req) {
        return workflowEngineService.evaluate(req.definition(), req.eventType(), req.quantity());
    }

    @PostMapping("/approvals/decision")
    @Operation(summary = "Approve or reject a pending workflow approval step")
    public ApprovalInstance decide(@Valid @RequestBody ApprovalDecisionRequest req) {
        return workflowEngineService.decide(req.approval(), req.approve(), req.comment());
    }
}
