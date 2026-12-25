package com.warehouseos.shared.api;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ApiConventionsTest.ProbeController.class)
@Import({CorrelationIdFilter.class, GlobalExceptionHandler.class, ApiConventionsTest.ProbeController.class})
class ApiConventionsTest {

    @Autowired
    private MockMvc mockMvc;

    @RestController
    static class ProbeController {
        @GetMapping("/probe/stock-conflict")
        String stockConflict() {
            throw new WosException(WosErrorCode.INSUFFICIENT_STOCK, "Available 2.000000 < requested 5.000000");
        }

        @GetMapping("/probe/boom")
        String boom() {
            throw new IllegalStateException("sensitive internal SQL detail");
        }
    }

    @Test
    void echoesCorrelationIdAndFormatsWosExceptionAsProblemJson() throws Exception {
        mockMvc.perform(get("/probe/stock-conflict").header(CorrelationIdFilter.HEADER_NAME, "corr-123"))
                .andExpect(status().isConflict())
                .andExpect(header().string(CorrelationIdFilter.HEADER_NAME, "corr-123"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("WOS-INV-409"))
                .andExpect(jsonPath("$.correlationId").value("corr-123"));
    }

    @Test
    void generatesCorrelationIdAndSanitizesUnexpectedErrors() throws Exception {
        mockMvc.perform(get("/probe/boom"))
                .andExpect(status().isInternalServerError())
                .andExpect(header().exists(CorrelationIdFilter.HEADER_NAME))
                .andExpect(jsonPath("$.code").value("WOS-SYS-500"))
                .andExpect(jsonPath("$.detail").value(
                        "An unexpected error occurred. Reference correlationId when contacting support."));
    }

    @Test
    void pageResponseComputesTotalPages() {
        PageResponse<String> pr = PageResponse.of(List.of("a", "b"), 0, 2, 5);
        assertEquals(3, pr.totalPages());
        assertEquals(5, pr.totalElements());
    }
}
