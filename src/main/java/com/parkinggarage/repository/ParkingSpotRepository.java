package com.parkinggarage.repository;

import com.parkinggarage.enums.ParkingSpotStatus;
import com.parkinggarage.entity.ParkingSpotEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ParkingSpotRepository extends JpaRepository<ParkingSpotEntity, Long> {
    boolean existsByBay_BayIdAndSpotNumberIgnoreCase(Long bayId, String spotNumber);
    List<ParkingSpotEntity> findAllByBay_Floor_Garage_GarageIdOrderByBay_Floor_FloorNumberAscBay_BayNameAscSpotNumberAsc(Long garageId);
    List<ParkingSpotEntity> findAllByBay_Floor_Garage_GarageIdAndStatusOrderByBay_Floor_FloorNumberAscBay_BayNameAscSpotNumberAsc(
            Long garageId, ParkingSpotStatus status);
    Optional<ParkingSpotEntity> findBySpotIdAndBay_Floor_Garage_GarageId(Long spotId, Long garageId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select spot
            from ParkingSpotEntity spot
            join spot.bay bay
            join bay.floor floor
            join floor.garage garage
            where garage.garageId = :garageId
              and garage.status = com.parkinggarage.enums.GarageStatus.ACTIVE
              and spot.status = com.parkinggarage.enums.ParkingSpotStatus.AVAILABLE
            order by floor.floorNumber, bay.bayName, spot.spotNumber
            """)
    List<ParkingSpotEntity> findAvailableSpotsForUpdate(@Param("garageId") Long garageId, Pageable pageable);
}
