package com.parkinggarage.repository;

import com.parkinggarage.entity.BayEntity;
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
class BayRepositoryTest {
    @Mock
    private BayRepository bayRepository;

    @Test
    void delegatesBayQueries() {
        BayEntity bay = new BayEntity(null, "A");
        List<BayEntity> bays = List.of(bay);
        when(bayRepository.existsByFloor_FloorIdAndBayNameIgnoreCase(3L, "a")).thenReturn(true);
        when(bayRepository.findAllByFloor_FloorIdOrderByBayNameAsc(3L)).thenReturn(bays);
        when(bayRepository.findByBayIdAndFloor_Garage_GarageId(4L, 7L)).thenReturn(Optional.of(bay));

        assertTrue(bayRepository.existsByFloor_FloorIdAndBayNameIgnoreCase(3L, "a"));
        assertEquals(bays, bayRepository.findAllByFloor_FloorIdOrderByBayNameAsc(3L));
        assertEquals(bay, bayRepository.findByBayIdAndFloor_Garage_GarageId(4L, 7L).orElseThrow());

        verify(bayRepository).existsByFloor_FloorIdAndBayNameIgnoreCase(3L, "a");
        verify(bayRepository).findAllByFloor_FloorIdOrderByBayNameAsc(3L);
        verify(bayRepository).findByBayIdAndFloor_Garage_GarageId(4L, 7L);
    }
}
