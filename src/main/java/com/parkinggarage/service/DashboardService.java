package com.parkinggarage.service;

import com.parkinggarage.common.exception.ResourceNotFoundException;
import com.parkinggarage.dto.DashboardBayResponse;
import com.parkinggarage.dto.DashboardFloorResponse;
import com.parkinggarage.dto.DashboardResponse;
import com.parkinggarage.dto.RecentActivityResponse;
import com.parkinggarage.dto.SpotLocationResponse;
import com.parkinggarage.repository.GarageRepository;
import com.parkinggarage.repository.ParkingSpotRepository;
import com.parkinggarage.enums.ParkingSpotStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DashboardService {
    private final GarageRepository garageRepository;
    private final ParkingSpotRepository parkingSpotRepository;
    private final ParkingService parkingService;

    public DashboardService(
            GarageRepository garageRepository,
            ParkingSpotRepository parkingSpotRepository,
            ParkingService parkingService) {
        this.garageRepository = garageRepository;
        this.parkingSpotRepository = parkingSpotRepository;
        this.parkingService = parkingService;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(Long garageId) {
        var garage = garageRepository.findById(garageId)
                .orElseThrow(() -> new ResourceNotFoundException("Garage " + garageId + " was not found"));
        var spots = parkingSpotRepository
                .findAllByBay_Floor_Garage_GarageIdOrderByBay_Floor_FloorNumberAscBay_BayNameAscSpotNumberAsc(garageId);
        long totalSpots = spots.size();
        long availableSpots = spots.stream()
                .filter(spot -> spot.getStatus() == ParkingSpotStatus.AVAILABLE).count();
        List<DashboardFloorResponse> floors = garage.getFloors().stream()
                .sorted((first, second) -> first.getFloorNumber().compareTo(second.getFloorNumber()))
                .map(floor -> {
                    var floorSpots = spots.stream()
                            .filter(spot -> spot.getBay().getFloor().getFloorId().equals(floor.getFloorId()))
                            .toList();
                    long floorAvailable = floorSpots.stream()
                            .filter(spot -> spot.getStatus() == ParkingSpotStatus.AVAILABLE).count();
                    List<DashboardBayResponse> bays = floor.getBays().stream()
                            .sorted((first, second) -> first.getBayName().compareTo(second.getBayName()))
                            .map(bay -> {
                                long bayTotal = bay.getSpots().size();
                                long bayAvailable = bay.getSpots().stream()
                                        .filter(spot -> spot.getStatus() == ParkingSpotStatus.AVAILABLE).count();
                                return new DashboardBayResponse(
                                        bay.getBayName(), bayTotal, bayTotal - bayAvailable);
                            })
                            .toList();
                    return new DashboardFloorResponse(
                            floor.getFloorNumber(), floorSpots.size(), floorSpots.size() - floorAvailable,
                            floorAvailable, bays);
                })
                .toList();
        List<RecentActivityResponse> recentActivity = parkingService.getRecentSessions(garageId).stream()
                .map(session -> new RecentActivityResponse(
                        session.sessionId(),
                        session.licensePlate(),
                        session.checkOutTime() == null ? "Checked In" : "Checked Out",
                        session.checkOutTime() == null ? session.checkInTime() : session.checkOutTime(),
                        new SpotLocationResponse(
                                session.floorNumber(), session.bayName(), session.spotNumber())))
                .toList();
        return new DashboardResponse(
                totalSpots,
                availableSpots,
                totalSpots - availableSpots,
                totalSpots == 0 ? 0 : (int) Math.round((totalSpots - availableSpots) * 100.0 / totalSpots),
                floors,
                recentActivity);
    }
}
