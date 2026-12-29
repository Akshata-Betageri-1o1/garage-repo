package com.parkinggarage.service;

import com.parkinggarage.common.exception.ResourceNotFoundException;
import com.parkinggarage.dto.ParkingSessionResponse;
import com.parkinggarage.entity.BayEntity;
import com.parkinggarage.entity.FloorEntity;
import com.parkinggarage.entity.GarageEntity;
import com.parkinggarage.entity.ParkingSpotEntity;
import com.parkinggarage.enums.ParkingSpotStatus;
import com.parkinggarage.repository.GarageRepository;
import com.parkinggarage.repository.ParkingSpotRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {
    @Mock
    private GarageRepository garageRepository;
    @Mock
    private ParkingSpotRepository parkingSpotRepository;
    @Mock
    private ParkingService parkingService;

    @InjectMocks
    private DashboardService dashboardService;

    @Test
    void summarizesAvailabilityFloorsAndRecentActivity() {
        GarageEntity garage = new GarageEntity("G1", "Garage", null, null);
        FloorEntity floor = new FloorEntity(garage, 1, "Floor 1");
        ReflectionTestUtils.setField(floor, "floorId", 2L);
        garage.addFloor(floor);
        BayEntity bay = new BayEntity(floor, "A");
        floor.addBay(bay);
        ParkingSpotEntity available = new ParkingSpotEntity(bay, "01");
        ParkingSpotEntity occupied = new ParkingSpotEntity(bay, "02");
        occupied.setStatus(ParkingSpotStatus.OCCUPIED);
        bay.addSpot(available);
        bay.addSpot(occupied);
        Instant checkedInAt = Instant.parse("2026-01-01T10:00:00Z");
        ParkingSessionResponse recent = new ParkingSessionResponse(
                9L, 7L, "Garage", 1, "A", "02", "ABC123", checkedInAt, null, 5L);

        when(garageRepository.findById(7L)).thenReturn(Optional.of(garage));
        when(parkingSpotRepository
                .findAllByBay_Floor_Garage_GarageIdOrderByBay_Floor_FloorNumberAscBay_BayNameAscSpotNumberAsc(7L))
                .thenReturn(List.of(available, occupied));
        when(parkingService.getRecentSessions(7L)).thenReturn(List.of(recent));

        var summary = dashboardService.getDashboard(7L);

        assertEquals(2, summary.totalSpots());
        assertEquals(1, summary.availableSpots());
        assertEquals(1, summary.occupiedSpots());
        assertEquals(50, summary.occupancyRate());
        assertEquals(1, summary.floors().size());
        assertEquals(1, summary.floors().get(0).availableSpots());
        assertEquals(1, summary.floors().get(0).bays().get(0).occupiedSpots());
        assertEquals(1, summary.recentActivity().size());
        assertEquals("Checked In", summary.recentActivity().get(0).activity());
        verify(parkingService).getRecentSessions(7L);
    }

    @Test
    void rejectsUnknownGarage() {
        when(garageRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> dashboardService.getDashboard(99L));
    }
}
