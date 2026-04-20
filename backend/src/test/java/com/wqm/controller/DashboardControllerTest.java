package com.wqm.controller;

import com.wqm.dto.DashboardStatusDTO;
import com.wqm.dto.LineMetricDTO;
import com.wqm.service.DashboardService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DashboardController.class)
class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DashboardService dashboardService;

    @Test
    void returnsDashboardStatus() throws Exception {
        when(dashboardService.getDashboardStatus()).thenReturn(new DashboardStatusDTO(
                List.of(new LineMetricDTO(1L, "Line", "Zone", BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, false, false, false, true, null)),
                1,
                1,
                "2026-04-20T00:00:00"
        ));

        mockMvc.perform(get("/api/v1/dashboard/status").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}
