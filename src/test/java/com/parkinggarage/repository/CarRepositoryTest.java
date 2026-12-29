package com.parkinggarage.repository;

import com.parkinggarage.entity.CarEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CarRepositoryTest {
    @Mock
    private CarRepository carRepository;

    @Test
    void delegatesCarLookups() {
        CarEntity car = new CarEntity("MH12AB1234");
        when(carRepository.findByLicensePlate("MH12AB1234")).thenReturn(Optional.of(car));
        when(carRepository.existsByLicensePlate("MH12AB1234")).thenReturn(true);

        assertEquals(car, carRepository.findByLicensePlate("MH12AB1234").orElseThrow());
        assertTrue(carRepository.existsByLicensePlate("MH12AB1234"));

        verify(carRepository).findByLicensePlate("MH12AB1234");
        verify(carRepository).existsByLicensePlate("MH12AB1234");
    }
}
