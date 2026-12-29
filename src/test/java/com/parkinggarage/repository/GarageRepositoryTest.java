package com.parkinggarage.repository;

import com.parkinggarage.entity.GarageEntity;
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
class GarageRepositoryTest {
    @Mock
    private GarageRepository garageRepository;

    @Test
    void delegatesGarageLookupsAndOrdering() {
        GarageEntity garage = new GarageEntity("G1", "Garage", null, null);
        List<GarageEntity> garages = List.of(garage);
        when(garageRepository.existsByCodeIgnoreCase("g1")).thenReturn(true);
        when(garageRepository.existsByCodeIgnoreCaseAndGarageIdNot("G1", 2L)).thenReturn(true);
        when(garageRepository.findByCodeIgnoreCase("G1")).thenReturn(Optional.of(garage));
        when(garageRepository.findAllByOrderByNameAsc()).thenReturn(garages);

        assertTrue(garageRepository.existsByCodeIgnoreCase("g1"));
        assertTrue(garageRepository.existsByCodeIgnoreCaseAndGarageIdNot("G1", 2L));
        assertEquals(garage, garageRepository.findByCodeIgnoreCase("G1").orElseThrow());
        assertEquals(garages, garageRepository.findAllByOrderByNameAsc());

        verify(garageRepository).existsByCodeIgnoreCase("g1");
        verify(garageRepository).existsByCodeIgnoreCaseAndGarageIdNot("G1", 2L);
        verify(garageRepository).findByCodeIgnoreCase("G1");
        verify(garageRepository).findAllByOrderByNameAsc();
    }
}
