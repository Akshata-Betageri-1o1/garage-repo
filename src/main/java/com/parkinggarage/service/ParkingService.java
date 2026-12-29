package com.parkinggarage.service;

import com.parkinggarage.enums.GarageStatus;
import com.parkinggarage.enums.ParkingSpotStatus;
import com.parkinggarage.exception.BadRequestException;
import com.parkinggarage.exception.ConflictException;
import com.parkinggarage.exception.ResourceNotFoundException;
import com.parkinggarage.entity.GarageEntity;
import com.parkinggarage.entity.ParkingSpotEntity;
import com.parkinggarage.repository.GarageRepository;
import com.parkinggarage.repository.ParkingSpotRepository;
import com.parkinggarage.dto.CheckInRequest;
import com.parkinggarage.dto.CheckOutRequest;
import com.parkinggarage.dto.HistoryItemResponse;
import com.parkinggarage.dto.ParkingSessionResponse;
import com.parkinggarage.entity.ParkingSessionEntity;
import com.parkinggarage.repository.ParkingSessionRepository;
import com.parkinggarage.entity.CarEntity;
import com.parkinggarage.repository.CarRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Service
public class ParkingService {
    private static final Logger logger = LoggerFactory.getLogger(ParkingService.class);

    private final GarageRepository garageRepository;
    private final CarRepository carRepository;
    private final ParkingSpotRepository parkingSpotRepository;
    private final ParkingSessionRepository parkingSessionRepository;

    public ParkingService(
            GarageRepository garageRepository,
            CarRepository carRepository,
            ParkingSpotRepository parkingSpotRepository,
            ParkingSessionRepository parkingSessionRepository) {
        this.garageRepository = garageRepository;
        this.carRepository = carRepository;
        this.parkingSpotRepository = parkingSpotRepository;
        this.parkingSessionRepository = parkingSessionRepository;
    }

    @Transactional
    public ParkingSessionResponse checkIn(CheckInRequest request) {
        GarageEntity garage = garageRepository.findById(request.garageId())
                .orElseThrow(() -> new ResourceNotFoundException("Garage " + request.garageId() + " was not found"));
        if (garage.getStatus() != GarageStatus.ACTIVE) {
            throw new ConflictException("Vehicles cannot check in to an inactive garage");
        }

        String licensePlate = normalizeLicensePlate(request.licensePlate());
        CarEntity car = carRepository.findByLicensePlate(licensePlate)
                .orElseGet(() -> carRepository.save(new CarEntity(licensePlate)));
        if (parkingSessionRepository.existsByCar_CarIdAndCheckOutTimeIsNull(car.getCarId())) {
            throw new ConflictException("This vehicle already has an active parking session");
        }

        List<ParkingSpotEntity> available = parkingSpotRepository.findAvailableSpotsForUpdate(
                garage.getGarageId(), PageRequest.of(0, 1));
        if (available.isEmpty()) {
            throw new ConflictException("There are no available parking spots in this garage");
        }
        ParkingSpotEntity spot = available.get(0);
        spot.setStatus(ParkingSpotStatus.OCCUPIED);
        ParkingSessionEntity session = parkingSessionRepository.save(new ParkingSessionEntity(car, spot));
        ParkingSessionResponse response = toResponse(session);
        logger.info("Parking check-in completed: sessionId={}, garageId={}, spotNumber={}",
                response.sessionId(), response.garageId(), response.spotNumber());
        return response;
    }

    @Transactional
    public ParkingSessionResponse checkOut(CheckOutRequest request) {
        String licensePlate = normalizeLicensePlate(request.licensePlate());
        ParkingSessionEntity session = parkingSessionRepository.findActiveForUpdate(licensePlate, request.garageId())
                .orElseThrow(() -> new ResourceNotFoundException("No active parking session was found for this vehicle"));

        session.setCheckOutTime(Instant.now());
        session.getSpot().setStatus(ParkingSpotStatus.AVAILABLE);
        ParkingSessionResponse response = toResponse(session);
        logger.info("Parking check-out completed: sessionId={}, garageId={}, spotNumber={}",
                response.sessionId(), response.garageId(), response.spotNumber());
        return response;
    }

    @Transactional(readOnly = true)
    public List<HistoryItemResponse> getHistory(
            Long garageId, String licensePlate, Instant fromTime, Instant toTime, int limit) {
        if (garageId != null && !garageRepository.existsById(garageId)) {
            throw new ResourceNotFoundException("Garage " + garageId + " was not found");
        }
        if (fromTime != null && toTime != null && fromTime.isAfter(toTime)) {
            throw new BadRequestException("fromTime must be earlier than or equal to toTime");
        }
        String normalizedPlate = licensePlate == null || licensePlate.isBlank()
                ? null : normalizeLicensePlate(licensePlate);
        return parkingSessionRepository.searchHistory(
                        garageId, normalizedPlate, fromTime, toTime, PageRequest.of(0, limit))
                .stream().map(this::toHistoryItem).toList();
    }

    @Transactional(readOnly = true)
    public List<ParkingSessionResponse> getActiveSessions(Long garageId) {
        if (!garageRepository.existsById(garageId)) {
            throw new ResourceNotFoundException("Garage " + garageId + " was not found");
        }
        return parkingSessionRepository
                .findAllBySpot_Bay_Floor_Garage_GarageIdAndCheckOutTimeIsNullOrderByCheckInTimeDesc(garageId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ParkingSessionResponse> getRecentSessions(Long garageId) {
        if (!garageRepository.existsById(garageId)) {
            throw new ResourceNotFoundException("Garage " + garageId + " was not found");
        }
        return parkingSessionRepository
                .findTop5BySpot_Bay_Floor_Garage_GarageIdOrderByCheckInTimeDesc(garageId)
                .stream().map(this::toResponse).toList();
    }

    public ParkingSessionResponse toResponse(ParkingSessionEntity session) {
        var spot = session.getSpot();
        var floor = spot.getBay().getFloor();
        var garage = floor.getGarage();
        Instant end = session.getCheckOutTime() == null ? Instant.now() : session.getCheckOutTime();
        return new ParkingSessionResponse(
                session.getSessionId(),
                garage.getGarageId(),
                garage.getName(),
                floor.getFloorNumber(),
                spot.getBay().getBayName(),
                spot.getSpotNumber(),
                session.getCar().getLicensePlate(),
                session.getCheckInTime(),
                session.getCheckOutTime(),
                Math.max(0, Duration.between(session.getCheckInTime(), end).toMinutes()));
    }

    private HistoryItemResponse toHistoryItem(ParkingSessionEntity session) {
        ParkingSessionResponse response = toResponse(session);
        return new HistoryItemResponse(
                response.sessionId(), response.garageId(), response.garageName(), response.licensePlate(),
                response.floorNumber(), response.bayName(), response.spotNumber(),
                response.checkInTime(), response.checkOutTime(), response.durationMinutes());
    }

    private static String normalizeLicensePlate(String plate) {
        return plate.trim().toUpperCase(Locale.ROOT);
    }
}
