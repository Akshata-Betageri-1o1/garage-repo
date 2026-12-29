package com.parkinggarage.service;

import com.parkinggarage.common.exception.ConflictException;
import com.parkinggarage.common.exception.ResourceNotFoundException;
import com.parkinggarage.enums.GarageStatus;
import com.parkinggarage.dto.BayCreateRequest;
import com.parkinggarage.dto.BayResponse;
import com.parkinggarage.dto.FloorCreateRequest;
import com.parkinggarage.dto.FloorResponse;
import com.parkinggarage.dto.GarageCreateRequest;
import com.parkinggarage.dto.GarageResponse;
import com.parkinggarage.dto.GarageUpdateRequest;
import com.parkinggarage.dto.ParkingSpotCreateRequest;
import com.parkinggarage.dto.ParkingSpotResponse;
import com.parkinggarage.entity.BayEntity;
import com.parkinggarage.entity.FloorEntity;
import com.parkinggarage.entity.GarageEntity;
import com.parkinggarage.entity.ParkingSpotEntity;
import com.parkinggarage.repository.BayRepository;
import com.parkinggarage.repository.FloorRepository;
import com.parkinggarage.repository.GarageRepository;
import com.parkinggarage.repository.ParkingSpotRepository;
import com.parkinggarage.entity.ParkingSessionEntity;
import com.parkinggarage.repository.ParkingSessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class GarageService {
    private static final int BAYS_PER_FLOOR = 2;
    private static final int SPOTS_PER_BAY = 5;

    private final GarageRepository garageRepository;
    private final FloorRepository floorRepository;
    private final BayRepository bayRepository;
    private final ParkingSpotRepository parkingSpotRepository;
    private final ParkingSessionRepository parkingSessionRepository;

    public GarageService(
            GarageRepository garageRepository,
            FloorRepository floorRepository,
            BayRepository bayRepository,
            ParkingSpotRepository parkingSpotRepository,
            ParkingSessionRepository parkingSessionRepository) {
        this.garageRepository = garageRepository;
        this.floorRepository = floorRepository;
        this.bayRepository = bayRepository;
        this.parkingSpotRepository = parkingSpotRepository;
        this.parkingSessionRepository = parkingSessionRepository;
    }

    @Transactional
    public GarageResponse createGarage(GarageCreateRequest request) {
        String code = normalizeCode(request.code());
        if (garageRepository.existsByCodeIgnoreCase(code)) {
            throw new ConflictException("A garage with code " + code + " already exists");
        }

        GarageEntity garage = new GarageEntity(
                code, request.name().trim(), trimToNull(request.address()), trimToNull(request.city()));
        for (int floorNumber = 1; floorNumber <= request.floorCount(); floorNumber++) {
            garage.addFloor(createStandardFloor(garage, floorNumber, "Floor " + floorNumber));
        }
        return toResponse(garageRepository.save(garage));
    }

    @Transactional(readOnly = true)
    public List<GarageResponse> getGarages() {
        return garageRepository.findAllByOrderByNameAsc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public GarageResponse getGarage(Long garageId) {
        return toResponse(requireGarage(garageId));
    }

    @Transactional
    public GarageResponse updateGarage(Long garageId, GarageUpdateRequest request) {
        GarageEntity garage = requireGarage(garageId);
        String code = normalizeCode(request.code());
        if (garageRepository.existsByCodeIgnoreCaseAndGarageIdNot(code, garageId)) {
            throw new ConflictException("A garage with code " + code + " already exists");
        }
        garage.setCode(code);
        garage.setName(request.name().trim());
        garage.setAddress(trimToNull(request.address()));
        garage.setCity(trimToNull(request.city()));
        return toResponse(garage);
    }

    @Transactional
    public GarageResponse setGarageStatus(Long garageId, GarageStatus status) {
        GarageEntity garage = requireGarage(garageId);
        if (status == GarageStatus.INACTIVE
                && parkingSessionRepository.existsBySpot_Bay_Floor_Garage_GarageIdAndCheckOutTimeIsNull(garageId)) {
            throw new ConflictException("A garage with active parking sessions cannot be deactivated");
        }
        garage.setStatus(status);
        return toResponse(garage);
    }

    @Transactional
    public FloorResponse addFloor(Long garageId, FloorCreateRequest request) {
        GarageEntity garage = requireGarage(garageId);
        if (floorRepository.existsByGarage_GarageIdAndFloorNumber(garageId, request.floorNumber())) {
            throw new ConflictException("Floor " + request.floorNumber() + " already exists");
        }
        FloorEntity floor = createStandardFloor(
                garage, request.floorNumber(), trimToNull(request.floorName()));
        garage.addFloor(floor);
        floorRepository.save(floor);
        return toResponse(floor);
    }

    @Transactional
    public BayResponse addBay(Long floorId, BayCreateRequest request) {
        FloorEntity floor = floorRepository.findById(floorId)
                .orElseThrow(() -> new ResourceNotFoundException("Floor " + floorId + " was not found"));
        String bayName = request.bayName().trim();
        if (bayRepository.existsByFloor_FloorIdAndBayNameIgnoreCase(floorId, bayName)) {
            throw new ConflictException("Bay " + bayName + " already exists on this floor");
        }
        BayEntity bay = new BayEntity(floor, bayName);
        for (int i = 1; i <= SPOTS_PER_BAY; i++) {
            bay.addSpot(new ParkingSpotEntity(bay, String.format(Locale.ROOT, "%02d", i)));
        }
        return toResponse(bayRepository.save(bay));
    }

    @Transactional
    public ParkingSpotResponse addSpot(Long bayId, ParkingSpotCreateRequest request) {
        BayEntity bay = bayRepository.findById(bayId)
                .orElseThrow(() -> new ResourceNotFoundException("Bay " + bayId + " was not found"));
        String spotNumber = request.spotNumber().trim();
        if (parkingSpotRepository.existsByBay_BayIdAndSpotNumberIgnoreCase(bayId, spotNumber)) {
            throw new ConflictException("Spot " + spotNumber + " already exists in this bay");
        }
        return toResponse(parkingSpotRepository.save(new ParkingSpotEntity(bay, spotNumber)));
    }

    @Transactional(readOnly = true)
    public List<ParkingSpotResponse> getSpots(Long garageId) {
        requireGarage(garageId);
        Map<Long, ParkingSessionEntity> activeSessions =
                parkingSessionRepository
                        .findAllBySpot_Bay_Floor_Garage_GarageIdAndCheckOutTimeIsNullOrderByCheckInTimeDesc(garageId)
                        .stream()
                        .collect(Collectors.toMap(session -> session.getSpot().getSpotId(), session -> session));
        return parkingSpotRepository
                .findAllByBay_Floor_Garage_GarageIdOrderByBay_Floor_FloorNumberAscBay_BayNameAscSpotNumberAsc(garageId)
                .stream().map(spot -> {
                    var session = activeSessions.get(spot.getSpotId());
                    return toResponse(spot, session);
                }).toList();
    }

    private GarageEntity requireGarage(Long garageId) {
        return garageRepository.findById(garageId)
                .orElseThrow(() -> new ResourceNotFoundException("Garage " + garageId + " was not found"));
    }

    private FloorEntity createStandardFloor(GarageEntity garage, int floorNumber, String floorName) {
        FloorEntity floor = new FloorEntity(garage, floorNumber,
                floorName == null ? "Floor " + floorNumber : floorName);
        for (int bayIndex = 0; bayIndex < BAYS_PER_FLOOR; bayIndex++) {
            String bayName = String.valueOf((char) ('A' + bayIndex));
            BayEntity bay = new BayEntity(floor, bayName);
            for (int spotNumber = 1; spotNumber <= SPOTS_PER_BAY; spotNumber++) {
                bay.addSpot(new ParkingSpotEntity(bay, String.format(Locale.ROOT, "%02d", spotNumber)));
            }
            floor.addBay(bay);
        }
        return floor;
    }

    private GarageResponse toResponse(GarageEntity garage) {
        List<FloorResponse> floors = garage.getFloors().stream()
                .sorted((first, second) -> first.getFloorNumber().compareTo(second.getFloorNumber()))
                .map(this::toResponse)
                .toList();
        return new GarageResponse(
                garage.getGarageId(), garage.getCode(), garage.getName(),
                garage.getAddress(), garage.getCity(), garage.getStatus(), floors);
    }

    private FloorResponse toResponse(FloorEntity floor) {
        return new FloorResponse(
                floor.getFloorId(),
                floor.getFloorNumber(),
                floor.getFloorName(),
                floor.getBays().stream()
                        .sorted((first, second) -> first.getBayName().compareTo(second.getBayName()))
                        .map(this::toResponse)
                        .toList());
    }

    private BayResponse toResponse(BayEntity bay) {
        return new BayResponse(
                bay.getBayId(),
                bay.getBayName(),
                bay.getSpots().stream()
                        .sorted((first, second) -> first.getSpotNumber().compareTo(second.getSpotNumber()))
                        .map(this::toResponse)
                        .toList());
    }

    private ParkingSpotResponse toResponse(ParkingSpotEntity spot) {
        return toResponse(spot, null);
    }

    private ParkingSpotResponse toResponse(
            ParkingSpotEntity spot, ParkingSessionEntity session) {
        return new ParkingSpotResponse(
                spot.getSpotId(),
                spot.getBay().getFloor().getFloorNumber(),
                spot.getBay().getBayName(),
                spot.getSpotNumber(),
                spot.getStatus(),
                session == null ? null : session.getCar().getLicensePlate(),
                session == null ? null : session.getCheckInTime());
    }

    private static String normalizeCode(String code) {
        return code.trim().toUpperCase(Locale.ROOT);
    }

    private static String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
