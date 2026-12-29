package com.parkinggarage.repository;

import com.parkinggarage.entity.FloorEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FloorRepositoryTest {
    @Mock
    private FloorRepository floorRepository;

    @Test
    void delegatesFloorQueries() {
        FloorEntity floor = new FloorEntity(null, 2, "Second");
        List<FloorEntity> floors = List.of(floor);
        when(floorRepository.existsByGarage_GarageIdAndFloorNumber(7L, 2)).thenReturn(true);
        when(floorRepository.findAllByGarage_GarageIdOrderByFloorNumberAsc(7L)).thenReturn(floors);
        when(floorRepository.findByFloorIdAndGarage_GarageId(12L, 7L)).thenReturn(Optional.of(floor));

        assertTrue(floorRepository.existsByGarage_GarageIdAndFloorNumber(7L, 2));
        assertEquals(floors, floorRepository.findAllByGarage_GarageIdOrderByFloorNumberAsc(7L));
        assertEquals(floor, floorRepository.findByFloorIdAndGarage_GarageId(12L, 7L).orElseThrow());

        verify(floorRepository).existsByGarage_GarageIdAndFloorNumber(7L, 2);
        verify(floorRepository).findAllByGarage_GarageIdOrderByFloorNumberAsc(7L);
        verify(floorRepository).findByFloorIdAndGarage_GarageId(12L, 7L);
    }
}
