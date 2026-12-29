package com.parkinggarage.repository;

import com.parkinggarage.entity.GarageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GarageRepository extends JpaRepository<GarageEntity, Long> {
    boolean existsByCodeIgnoreCase(String code);
    boolean existsByCodeIgnoreCaseAndGarageIdNot(String code, Long garageId);
    Optional<GarageEntity> findByCodeIgnoreCase(String code);
    List<GarageEntity> findAllByOrderByNameAsc();
}
