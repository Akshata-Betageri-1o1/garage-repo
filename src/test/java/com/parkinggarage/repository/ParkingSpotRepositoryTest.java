package com.parkinggarage.repository;

import com.parkinggarage.entity.ParkingSpotEntity;
import com.parkinggarage.enums.ParkingSpotStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ParkingSpotRepositoryTest {
    @Mock
    private ParkingSpotRepository parkingSpotRepository;

    @Test
    void delegatesSpotQueries() {
        ParkingSpotEntity available = new ParkingSpotEntity(null, "A-01");
        ParkingSpotEntity occupied = new ParkingSpotEntity(null, "B-02");
        List<ParkingSpotEntity> allSpots = List.of(available, occupied);
        when(parkingSpotRepository.existsByBay_BayIdAndSpotNumberIgnoreCase(3L, "a-01")).thenReturn(true);
        when(parkingSpotRepository
                .findAllByBay_Floor_Garage_GarageIdOrderByBay_Floor_FloorNumberAscBay_BayNameAscSpotNumberAsc(7L))
                .thenReturn(allSpots);
        when(parkingSpotRepository
                .findAllByBay_Floor_Garage_GarageIdAndStatusOrderByBay_Floor_FloorNumberAscBay_BayNameAscSpotNumberAsc(
                        7L, ParkingSpotStatus.AVAILABLE))
                .thenReturn(List.of(available));
        when(parkingSpotRepository.findBySpotIdAndBay_Floor_Garage_GarageId(8L, 7L))
                .thenReturn(Optional.of(available));
        when(parkingSpotRepository.findAvailableSpotsForUpdate(7L, PageRequest.of(0, 1)))
                .thenReturn(List.of(available));

        assertTrue(parkingSpotRepository.existsByBay_BayIdAndSpotNumberIgnoreCase(3L, "a-01"));
        assertEquals(allSpots, parkingSpotRepository
                .findAllByBay_Floor_Garage_GarageIdOrderByBay_Floor_FloorNumberAscBay_BayNameAscSpotNumberAsc(7L));
        assertEquals(List.of(available), parkingSpotRepository
                .findAllByBay_Floor_Garage_GarageIdAndStatusOrderByBay_Floor_FloorNumberAscBay_BayNameAscSpotNumberAsc(
                        7L, ParkingSpotStatus.AVAILABLE));
        assertEquals(available, parkingSpotRepository.findBySpotIdAndBay_Floor_Garage_GarageId(8L, 7L).orElseThrow());
        assertEquals(List.of(available),
                parkingSpotRepository.findAvailableSpotsForUpdate(7L, PageRequest.of(0, 1)));

        verify(parkingSpotRepository).existsByBay_BayIdAndSpotNumberIgnoreCase(3L, "a-01");
        verify(parkingSpotRepository)
                .findAllByBay_Floor_Garage_GarageIdOrderByBay_Floor_FloorNumberAscBay_BayNameAscSpotNumberAsc(7L);
        verify(parkingSpotRepository)
                .findAllByBay_Floor_Garage_GarageIdAndStatusOrderByBay_Floor_FloorNumberAscBay_BayNameAscSpotNumberAsc(
                        7L, ParkingSpotStatus.AVAILABLE);
        verify(parkingSpotRepository).findBySpotIdAndBay_Floor_Garage_GarageId(8L, 7L);
        verify(parkingSpotRepository).findAvailableSpotsForUpdate(7L, PageRequest.of(0, 1));
    }
}
