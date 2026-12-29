package com.parkinggarage.repository;

import com.parkinggarage.entity.CarEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CarRepository extends JpaRepository<CarEntity, Long> {
    Optional<CarEntity> findByLicensePlate(String licensePlate);
    boolean existsByLicensePlate(String licensePlate);
}
