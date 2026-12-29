package com.parkinggarage.controller;

import com.parkinggarage.common.exception.BadRequestException;
import com.parkinggarage.dto.CheckInRequest;
import com.parkinggarage.dto.CheckOutRequest;
import com.parkinggarage.dto.HistoryItemResponse;
import com.parkinggarage.dto.ParkingSessionResponse;
import com.parkinggarage.service.ParkingService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ParkingControllerTest {
    @Mock
    private ParkingService parkingService;

    @InjectMocks
    private ParkingController controller;

    @Test
    void delegatesCheckInAndCheckOut() {
        CheckInRequest checkInRequest = new CheckInRequest(7L, "ABC123");
        CheckOutRequest checkOutRequest = new CheckOutRequest(7L, "ABC123");
        ParkingSessionResponse response = new ParkingSessionResponse(
                1L, 7L, "Garage", 1, "A", "01", "ABC123", Instant.now(), null, 0L);
        when(parkingService.checkIn(checkInRequest)).thenReturn(response);
        when(parkingService.checkOut(checkOutRequest)).thenReturn(response);

        assertSame(response, controller.checkIn(checkInRequest));
        assertSame(response, controller.checkOut(checkOutRequest));
        verify(parkingService).checkIn(checkInRequest);
        verify(parkingService).checkOut(checkOutRequest);
    }

    @Test
    void listsActiveSessionsAndHistoryWithRequestedFilters() {
        ParkingSessionResponse active = new ParkingSessionResponse(
                1L, 7L, "Garage", 1, "A", "01", "ABC123", Instant.now(), null, 0L);
        HistoryItemResponse history = new HistoryItemResponse(
                1L, 7L, "Garage", "ABC123", 1, "A", "01", Instant.now(), null, 0L);
        List<ParkingSessionResponse> activeSessions = List.of(active);
        List<HistoryItemResponse> historyItems = List.of(history);
        Instant from = Instant.parse("2026-01-01T00:00:00Z");
        Instant to = Instant.parse("2026-02-01T00:00:00Z");
        when(parkingService.getActiveSessions(7L)).thenReturn(activeSessions);
        when(parkingService.getHistory(7L, "ABC", from, to, 25)).thenReturn(historyItems);

        assertSame(activeSessions, controller.getActiveSessions(7L));
        assertSame(historyItems, controller.getHistory(7L, "ABC", from, to, 25));
        verify(parkingService).getActiveSessions(7L);
        verify(parkingService).getHistory(7L, "ABC", from, to, 25);
    }

    @Test
    void rejectsHistoryLimitsOutsideSupportedRange() {
        assertThrows(BadRequestException.class,
                () -> controller.getHistory(null, null, null, null, 0));
        assertThrows(BadRequestException.class,
                () -> controller.getHistory(null, null, null, null, 1001));
    }
}
