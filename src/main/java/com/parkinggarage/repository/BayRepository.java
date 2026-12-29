package com.parkinggarage.repository;

import com.parkinggarage.entity.BayEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BayRepository extends JpaRepository<BayEntity, Long> {
    boolean existsByFloor_FloorIdAndBayNameIgnoreCase(Long floorId, String bayName);
    List<BayEntity> findAllByFloor_FloorIdOrderByBayNameAsc(Long floorId);
    Optional<BayEntity> findByBayIdAndFloor_Garage_GarageId(Long bayId, Long garageId);
}
