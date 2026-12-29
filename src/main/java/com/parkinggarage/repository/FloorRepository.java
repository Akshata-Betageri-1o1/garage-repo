package com.parkinggarage.repository;

import com.parkinggarage.entity.FloorEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FloorRepository extends JpaRepository<FloorEntity, Long> {
    boolean existsByGarage_GarageIdAndFloorNumber(Long garageId, Integer floorNumber);
    List<FloorEntity> findAllByGarage_GarageIdOrderByFloorNumberAsc(Long garageId);
    Optional<FloorEntity> findByFloorIdAndGarage_GarageId(Long floorId, Long garageId);
}
