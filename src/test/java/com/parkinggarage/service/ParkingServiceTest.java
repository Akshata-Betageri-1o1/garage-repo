package com.parkinggarage.service;

import com.parkinggarage.dto.CheckInRequest;
import com.parkinggarage.dto.CheckOutRequest;
import com.parkinggarage.entity.BayEntity;
import com.parkinggarage.entity.CarEntity;
import com.parkinggarage.entity.FloorEntity;
import com.parkinggarage.entity.GarageEntity;
import com.parkinggarage.entity.ParkingSessionEntity;
import com.parkinggarage.entity.ParkingSpotEntity;
import com.parkinggarage.enums.GarageStatus;
import com.parkinggarage.enums.ParkingSpotStatus;
import com.parkinggarage.exception.BadRequestException;
import com.parkinggarage.exception.ConflictException;
import com.parkinggarage.exception.ResourceNotFoundException;
import com.parkinggarage.repository.CarRepository;
import com.parkinggarage.repository.GarageRepository;
import com.parkinggarage.repository.ParkingSessionRepository;
import com.parkinggarage.repository.ParkingSpotRepository;
import org.junit.jupiter.api.BeforeEach;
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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.data.domain.PageRequest.of;

@ExtendWith(MockitoExtension.class)
class ParkingServiceTest {
    @Mock
    private GarageRepository garageRepository;
    @Mock
    private CarRepository carRepository;
    @Mock
    private ParkingSpotRepository parkingSpotRepository;
    @Mock
    private ParkingSessionRepository parkingSessionRepository;

    @InjectMocks
    private ParkingService parkingService;

    private GarageEntity garage;
    private CarEntity car;
    private ParkingSpotEntity spot;
    private ParkingSessionEntity session;

    @BeforeEach
    void setUp() {
        garage = new GarageEntity("G1", "Garage", null, null);
        ReflectionTestUtils.setField(garage, "garageId", 7L);
        FloorEntity floor = new FloorEntity(garage, 1, "Floor 1");
        ReflectionTestUtils.setField(floor, "floorId", 3L);
        garage.addFloor(floor);
        BayEntity bay = new BayEntity(floor, "A");
        ReflectionTestUtils.setField(bay, "bayId", 4L);
        floor.addBay(bay);
        spot = new ParkingSpotEntity(bay, "01");
        ReflectionTestUtils.setField(spot, "spotId", 5L);
        bay.addSpot(spot);
        car = new CarEntity("ABC123");
        ReflectionTestUtils.setField(car, "carId", 6L);
        session = new ParkingSessionEntity(car, spot);
        ReflectionTestUtils.setField(session, "sessionId", 8L);
        ReflectionTestUtils.setField(session, "checkInTime", Instant.now().minusSeconds(120));
    }

    @Test
    void checksInNormalizedPlateIntoAvailableSpot() {
        when(garageRepository.findById(7L)).thenReturn(Optional.of(garage));
        when(carRepository.findByLicensePlate("ABC123")).thenReturn(Optional.of(car));
        when(parkingSessionRepository.existsByCar_CarIdAndCheckOutTimeIsNull(6L)).thenReturn(false);
        when(parkingSpotRepository.findAvailableSpotsForUpdate(eq(7L), any())).thenReturn(List.of(spot));
        when(parkingSessionRepository.save(any(ParkingSessionEntity.class)))
                .thenAnswer(invocation -> {
                    ParkingSessionEntity saved = invocation.getArgument(0, ParkingSessionEntity.class);
                    ReflectionTestUtils.setField(saved, "sessionId", 9L);
                    ReflectionTestUtils.setField(saved, "checkInTime", Instant.now());
                    return saved;
                });

        var response = parkingService.checkIn(new CheckInRequest(7L, " abc123 "));

        assertEquals("ABC123", response.licensePlate());
        assertEquals("01", response.spotNumber());
        assertEquals(ParkingSpotStatus.OCCUPIED, spot.getStatus());
        assertNotNull(response.checkInTime());
        verify(parkingSpotRepository).findAvailableSpotsForUpdate(eq(7L), eq(of(0, 1)));
    }

    @Test
    void rejectsCheckInForInactiveGarage() {
        garage.setStatus(GarageStatus.INACTIVE);
        when(garageRepository.findById(7L)).thenReturn(Optional.of(garage));

        assertThrows(ConflictException.class,
                () -> parkingService.checkIn(new CheckInRequest(7L, "ABC123")));
    }

    @Test
    void throwsNotFoundWhenCheckingInToUnknownGarage() {
        when(garageRepository.findById(404L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> parkingService.checkIn(new CheckInRequest(404L, "ABC123")));

        assertEquals("Garage 404 was not found", exception.getMessage());
    }

    @Test
    void rejectsDuplicateActiveSessionAndFullGarage() {
        when(garageRepository.findById(7L)).thenReturn(Optional.of(garage));
        when(carRepository.findByLicensePlate("ABC123")).thenReturn(Optional.of(car));
        when(parkingSessionRepository.existsByCar_CarIdAndCheckOutTimeIsNull(6L)).thenReturn(true);
        assertThrows(ConflictException.class,
                () -> parkingService.checkIn(new CheckInRequest(7L, "ABC123")));

        when(parkingSessionRepository.existsByCar_CarIdAndCheckOutTimeIsNull(6L)).thenReturn(false);
        when(parkingSpotRepository.findAvailableSpotsForUpdate(eq(7L), any())).thenReturn(List.of());
        assertThrows(ConflictException.class,
                () -> parkingService.checkIn(new CheckInRequest(7L, "ABC123")));
    }

    @Test
    void checksOutActiveSessionAndReleasesSpot() {
        when(parkingSessionRepository.findActiveForUpdate("ABC123", 7L)).thenReturn(Optional.of(session));

        var response = parkingService.checkOut(new CheckOutRequest(7L, " abc123 "));

        assertEquals("ABC123", response.licensePlate());
        assertNotNull(response.checkOutTime());
        assertEquals(ParkingSpotStatus.AVAILABLE, spot.getStatus());
    }

    @Test
    void rejectsCheckoutWithoutActiveSession() {
        when(parkingSessionRepository.findActiveForUpdate("ABC123", 7L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> parkingService.checkOut(new CheckOutRequest(7L, "ABC123")));
    }

    @Test
    void rejectsHistoryWithInvalidTimeRange() {
        Instant fromTime = Instant.parse("2026-02-01T00:00:00Z");
        Instant toTime = Instant.parse("2026-01-01T00:00:00Z");

        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> parkingService.getHistory(null, null, fromTime, toTime, 20));

        assertEquals("fromTime must be earlier than or equal to toTime", exception.getMessage());
    }

    @Test
    void throwsNotFoundForHistoryAndSessionQueriesOnUnknownGarage() {
        when(garageRepository.existsById(404L)).thenReturn(false);

        assertEquals("Garage 404 was not found",
                assertThrows(ResourceNotFoundException.class,
                        () -> parkingService.getHistory(404L, null, null, null, 20)).getMessage());
        assertEquals("Garage 404 was not found",
                assertThrows(ResourceNotFoundException.class,
                        () -> parkingService.getActiveSessions(404L)).getMessage());
        assertEquals("Garage 404 was not found",
                assertThrows(ResourceNotFoundException.class,
                        () -> parkingService.getRecentSessions(404L)).getMessage());
    }

    @Test
    void returnsHistoryAndActiveSessionsForGarage() {
        when(garageRepository.existsById(7L)).thenReturn(true);
        when(parkingSessionRepository.searchHistory(
                eq(7L), eq("ABC123"), eq(null), eq(null), eq(of(0, 20)))).thenReturn(List.of());
        when(parkingSessionRepository
                .findAllBySpot_Bay_Floor_Garage_GarageIdAndCheckOutTimeIsNullOrderByCheckInTimeDesc(7L))
                .thenReturn(List.of(session));

        assertEquals(List.of(), parkingService.getHistory(7L, " abc123 ", null, null, 20));
        assertEquals("ABC123", parkingService.getActiveSessions(7L).get(0).licensePlate());
    }
}
