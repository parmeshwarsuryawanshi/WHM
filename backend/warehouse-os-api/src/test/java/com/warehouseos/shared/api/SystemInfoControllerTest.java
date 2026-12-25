package com.warehouseos.shared.api;

import com.warehouseos.shared.domain.DomainPrimitives.Quantity;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SystemInfoController.class)
class SystemInfoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void systemInfoReturnsExpectedMetadata() throws Exception {
        mockMvc.perform(get("/api/v1/system/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.service").value("warehouse-os-api"))
                .andExpect(jsonPath("$.architecture").value("modular-monolith"))
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void quantityUsesExactSixDecimalScale() {
        Quantity a = new Quantity(new BigDecimal("10.1"));
        Quantity b = new Quantity(new BigDecimal("2.25"));
        assertEquals(new BigDecimal("12.350000"), a.add(b).value());
        assertTrue(a.subtract(new BigDecimal("11").signum() > 0 ? new Quantity(new BigDecimal("11")) : Quantity.ZERO).isNegative());
    }
}
