package com.parkinggarage.controller;

import com.parkinggarage.dto.DashboardResponse;
import com.parkinggarage.service.DashboardService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardControllerTest {
    @Mock
    private DashboardService dashboardService;

    @InjectMocks
    private DashboardController controller;

    @Test
    void returnsDashboardForGarage() {
        DashboardResponse response = new DashboardResponse(10, 8, 2, 20, List.of(), List.of());
        when(dashboardService.getDashboard(7L)).thenReturn(response);

        assertSame(response, controller.getDashboard(7L));
        verify(dashboardService).getDashboard(7L);
    }
}
