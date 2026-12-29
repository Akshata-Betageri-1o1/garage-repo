package com.parkinggarage.repository;

import com.parkinggarage.entity.ParkingSessionEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ParkingSessionRepository extends JpaRepository<ParkingSessionEntity, Long> {
    boolean existsByCar_CarIdAndCheckOutTimeIsNull(Long carId);
    boolean existsBySpot_Bay_Floor_Garage_GarageIdAndCheckOutTimeIsNull(Long garageId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select session
            from ParkingSessionEntity session
            where upper(session.car.licensePlate) = upper(:licensePlate)
              and session.checkOutTime is null
              and (:garageId is null or session.spot.bay.floor.garage.garageId = :garageId)
            """)
    Optional<ParkingSessionEntity> findActiveForUpdate(
            @Param("licensePlate") String licensePlate,
            @Param("garageId") Long garageId);

    @Query("""
            select session
            from ParkingSessionEntity session
            where (:garageId is null or session.spot.bay.floor.garage.garageId = :garageId)
              and (:licensePlate is null or
                   lower(session.car.licensePlate) like concat(concat('%', lower(:licensePlate)), '%'))
              and (:fromTime is null or session.checkInTime >= :fromTime)
              and (:toTime is null or session.checkInTime <= :toTime)
            order by session.checkInTime desc
            """)
    List<ParkingSessionEntity> searchHistory(
            @Param("garageId") Long garageId,
            @Param("licensePlate") String licensePlate,
            @Param("fromTime") Instant fromTime,
            @Param("toTime") Instant toTime,
            Pageable pageable);

    List<ParkingSessionEntity> findTop5BySpot_Bay_Floor_Garage_GarageIdOrderByCheckInTimeDesc(Long garageId);

    List<ParkingSessionEntity> findAllBySpot_Bay_Floor_Garage_GarageIdAndCheckOutTimeIsNullOrderByCheckInTimeDesc(
            Long garageId);
}
