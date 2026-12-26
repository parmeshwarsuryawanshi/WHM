package com.warehouseos.shared.api;

import com.warehouseos.outbound.api.OutboundController;
import com.warehouseos.outbound.application.AllocationService;
import com.warehouseos.outbound.domain.SalesOrder;
import com.warehouseos.packing.api.PackingController;
import com.warehouseos.packing.application.PackingService;
import com.warehouseos.packing.domain.PackingRecord;
import com.warehouseos.picking.api.PickingController;
import com.warehouseos.picking.application.PickingService;
import com.warehouseos.picking.domain.PickTask;
import com.warehouseos.shipping.api.ShippingController;
import com.warehouseos.shipping.application.ShippingService;
import com.warehouseos.shipping.domain.Shipment;
import com.warehouseos.workforce.api.WorkforceController;
import com.warehouseos.workforce.application.WorkforceService;
import com.warehouseos.workforce.domain.WorkforceTask;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        OutboundController.class,
        PickingController.class,
        PackingController.class,
        ShippingController.class,
        WorkforceController.class
})
class ExecutionControllersTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean private AllocationService allocationService;
    @MockitoBean private PickingService pickingService;
    @MockitoBean private PackingService packingService;
    @MockitoBean private ShippingService shippingService;
    @MockitoBean private WorkforceService workforceService;

    @Test
    void allocateEndpointReturnsAllocationResult() throws Exception {
        when(allocationService.allocate(any(), any(), any(), any(), any()))
                .thenReturn(new AllocationService.AllocationResult(
                        SalesOrder.Status.ALLOCATED, List.of(), BigDecimal.ZERO));

        UUID id = UUID.randomUUID();
        String body = """
                {
                  "warehouseId": "%s",
                  "ownerAccountId": "%s",
                  "demandedQty": 5.000000,
                  "policy": "FEFO",
                  "candidates": [{
                    "tenantId": "%s",
                    "orgId": "%s",
                    "warehouseId": "%s",
                    "ownerAccountId": "%s",
                    "locationId": "%s",
                    "skuId": "%s",
                    "status": "AVAILABLE",
                    "qtyAvailable": 10.000000,
                    "receiptSequence": 1
                  }]
                }
                """.formatted(id, id, id, id, id, id, id, id);

        mockMvc.perform(post("/api/v1/allocations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderStatus").value("ALLOCATED"));
    }

    @Test
    void packCartonEndpointReturns201Created() throws Exception {
        UUID id = UUID.randomUUID();
        when(packingService.packCarton(any(), any(), any(), any(), any()))
                .thenReturn(new PackingRecord(id, id, id, id, id, "CTN-001",
                        new BigDecimal("4.500000"), "LBL-CTN-001", Instant.now()));

        String body = """
                {
                  "warehouseId": "%s",
                  "ownerAccountId": "%s",
                  "salesOrderId": "%s",
                  "cartonCode": "CTN-001",
                  "weightKg": 4.5
                }
                """.formatted(id, id, id);

        mockMvc.perform(post("/api/v1/packing/cartons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cartonCode").value("CTN-001"))
                .andExpect(jsonPath("$.labelReference").value("LBL-CTN-001"));
    }

    @Test
    void packCartonRejectsMissingFieldsWith422() throws Exception {
        mockMvc.perform(post("/api/v1/packing/cartons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void workforceProductivityEndpointReturnsSummary() throws Exception {
        UUID userId = UUID.randomUUID();
        when(workforceService.summarizeOperator(any(), any()))
                .thenReturn(new WorkforceService.OperatorProductivity(
                        userId, 2, new BigDecimal("25.000000"), 12.0));

        String body = """
                {
                  "userId": "%s",
                  "tasks": [{
                    "id": "%s",
                    "tenantId": "%s",
                    "warehouseId": "%s",
                    "taskType": "PICK",
                    "referenceId": "%s",
                    "assignedUserId": "%s",
                    "units": 25,
                    "status": "COMPLETED"
                  }]
                }
                """.formatted(userId, UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), userId);

        mockMvc.perform(post("/api/v1/workforce/tasks/productivity")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completedTasks").value(2));
    }

    @Test
    void pickConfirmRequiresIdempotencyKeyHeader() throws Exception {
        mockMvc.perform(post("/api/v1/pick-tasks/confirm")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shipmentDispatchReturnsDispatched() throws Exception {
        UUID id = UUID.randomUUID();
        Shipment dispatched = new Shipment(id, id, id, id, id, id,
                "SHP-001", "BLUEDART", "TRK-123", Shipment.Status.DISPATCHED, Instant.now(), null);
        when(shippingService.confirmDispatch(any(), any(), any())).thenReturn(dispatched);

        String body = """
                {
                  "shipment": {
                    "id": "%s",
                    "tenantId": "%s",
                    "orgId": "%s",
                    "warehouseId": "%s",
                    "ownerAccountId": "%s",
                    "salesOrderId": "%s",
                    "shipmentNumber": "SHP-001",
                    "status": "READY"
                  },
                  "carrierCode": "BLUEDART",
                  "trackingNumber": "TRK-123"
                }
                """.formatted(id, id, id, id, id, id);

        mockMvc.perform(post("/api/v1/shipments/dispatch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DISPATCHED"))
                .andExpect(jsonPath("$.trackingNumber").value("TRK-123"));
    }
}
