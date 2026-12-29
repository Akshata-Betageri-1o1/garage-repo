package com.parkinggarage.service;

import com.parkinggarage.dto.BayCreateRequest;
import com.parkinggarage.dto.FloorCreateRequest;
import com.parkinggarage.dto.GarageCreateRequest;
import com.parkinggarage.dto.GarageUpdateRequest;
import com.parkinggarage.dto.ParkingSpotCreateRequest;
import com.parkinggarage.entity.BayEntity;
import com.parkinggarage.entity.FloorEntity;
import com.parkinggarage.entity.GarageEntity;
import com.parkinggarage.entity.ParkingSpotEntity;
import com.parkinggarage.enums.GarageStatus;
import com.parkinggarage.exception.ConflictException;
import com.parkinggarage.exception.ResourceNotFoundException;
import com.parkinggarage.repository.BayRepository;
import com.parkinggarage.repository.FloorRepository;
import com.parkinggarage.repository.GarageRepository;
import com.parkinggarage.repository.ParkingSessionRepository;
import com.parkinggarage.repository.ParkingSpotRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GarageServiceTest {
    @Mock
    private GarageRepository garageRepository;
    @Mock
    private FloorRepository floorRepository;
    @Mock
    private BayRepository bayRepository;
    @Mock
    private ParkingSpotRepository parkingSpotRepository;
    @Mock
    private ParkingSessionRepository parkingSessionRepository;

    @InjectMocks
    private GarageService garageService;

    @Test
    void createsNormalizedGarageWithStandardLayoutAndLocation() {
        when(garageRepository.existsByCodeIgnoreCase("NORTH-GARAGE")).thenReturn(false);
        when(garageRepository.save(any(GarageEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0, GarageEntity.class));

        var response = garageService.createGarage(
                new GarageCreateRequest(" north-garage ", " North Garage ",
                        " 10 Main Street ", " Seattle ", 2));

        assertEquals("NORTH-GARAGE", response.code());
        assertEquals("North Garage", response.name());
        assertEquals("10 Main Street", response.address());
        assertEquals("Seattle", response.city());
        assertEquals(2, response.floors().size());
        assertEquals(2, response.floors().get(0).bays().size());
        assertEquals(5, response.floors().get(0).bays().get(0).spots().size());
        verify(garageRepository).save(any(GarageEntity.class));
    }

    @Test
    void rejectsDuplicateGarageCode() {
        when(garageRepository.existsByCodeIgnoreCase("GARAGE")).thenReturn(true);

        assertThrows(ConflictException.class, () -> garageService.createGarage(
                new GarageCreateRequest("garage", "Garage", null, null, 1)));
    }

    @Test
    void throwsNotFoundForMissingGarageFloorAndBay() {
        when(garageRepository.findById(404L)).thenReturn(Optional.empty());
        when(floorRepository.findById(404L)).thenReturn(Optional.empty());
        when(bayRepository.findById(404L)).thenReturn(Optional.empty());

        assertEquals("Garage 404 was not found",
                assertThrows(ResourceNotFoundException.class, () -> garageService.getGarage(404L)).getMessage());
        assertEquals("Floor 404 was not found",
                assertThrows(ResourceNotFoundException.class,
                        () -> garageService.addBay(404L, new BayCreateRequest("A"))).getMessage());
        assertEquals("Bay 404 was not found",
                assertThrows(ResourceNotFoundException.class,
                        () -> garageService.addSpot(404L, new ParkingSpotCreateRequest("06"))).getMessage());
    }

    @Test
    void rejectsDuplicateGarageCodeOnUpdate() {
        GarageEntity garage = new GarageEntity("G1", "Garage", null, null);
        when(garageRepository.findById(7L)).thenReturn(Optional.of(garage));
        when(garageRepository.existsByCodeIgnoreCaseAndGarageIdNot("G2", 7L)).thenReturn(true);

        ConflictException exception = assertThrows(ConflictException.class,
                () -> garageService.updateGarage(
                        7L, new GarageUpdateRequest("G2", "Updated Garage", null, null)));

        assertEquals("A garage with code G2 already exists", exception.getMessage());
    }

    @Test
    void rejectsAddingDuplicateFloorBayAndSpot() {
        GarageEntity garage = new GarageEntity("G1", "Garage", null, null);
        FloorEntity floor = new FloorEntity(garage, 1, "Floor 1");
        BayEntity bay = new BayEntity(floor, "A");
        when(garageRepository.findById(7L)).thenReturn(Optional.of(garage));
        when(floorRepository.existsByGarage_GarageIdAndFloorNumber(7L, 2)).thenReturn(true);
        when(floorRepository.findById(3L)).thenReturn(Optional.of(floor));
        when(bayRepository.existsByFloor_FloorIdAndBayNameIgnoreCase(3L, "A")).thenReturn(true);
        when(bayRepository.findById(4L)).thenReturn(Optional.of(bay));
        when(parkingSpotRepository.existsByBay_BayIdAndSpotNumberIgnoreCase(4L, "06")).thenReturn(true);

        assertEquals("Floor 2 already exists",
                assertThrows(ConflictException.class,
                        () -> garageService.addFloor(7L, new FloorCreateRequest(2, "Floor 2"))).getMessage());
        assertEquals("Bay A already exists on this floor",
                assertThrows(ConflictException.class,
                        () -> garageService.addBay(3L, new BayCreateRequest(" A "))).getMessage());
        assertEquals("Spot 06 already exists in this bay",
                assertThrows(ConflictException.class,
                        () -> garageService.addSpot(4L, new ParkingSpotCreateRequest(" 06 "))).getMessage());
    }

    @Test
    void updatesGarageAddressAndCity() {
        GarageEntity garage = new GarageEntity("G1", "Garage", null, null);
        when(garageRepository.findById(7L)).thenReturn(Optional.of(garage));
        when(garageRepository.existsByCodeIgnoreCaseAndGarageIdNot("G1", 7L)).thenReturn(false);

        var updated = garageService.updateGarage(
                7L, new GarageUpdateRequest("G1", "Garage", " 42 Main ", "  Portland "));

        assertEquals("42 Main", updated.address());
        assertEquals("Portland", updated.city());
    }

    @Test
    void addsStandardFloorLayout() {
        GarageEntity garage = new GarageEntity("G1", "Garage", null, null);
        when(garageRepository.findById(7L)).thenReturn(Optional.of(garage));
        when(floorRepository.existsByGarage_GarageIdAndFloorNumber(7L, 2)).thenReturn(false);
        when(floorRepository.save(any(FloorEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0, FloorEntity.class));

        var floor = garageService.addFloor(7L, new FloorCreateRequest(2, "Floor 2"));

        assertEquals(2, floor.floorNumber());
        assertEquals(List.of("A", "B"), floor.bays().stream().map(bay -> bay.bayName()).toList());
        assertEquals(5, floor.bays().get(0).spots().size());
        verify(floorRepository).save(any(FloorEntity.class));
    }

    @Test
    void addsBayAndSpot() {
        GarageEntity garage = new GarageEntity("G1", "Garage", null, null);
        FloorEntity floor = new FloorEntity(garage, 1, "Floor 1");
        BayEntity bay = new BayEntity(floor, "A");
        when(floorRepository.findById(3L)).thenReturn(Optional.of(floor));
        when(bayRepository.existsByFloor_FloorIdAndBayNameIgnoreCase(3L, "C")).thenReturn(false);
        when(bayRepository.save(any(BayEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0, BayEntity.class));

        var addedBay = garageService.addBay(3L, new BayCreateRequest(" C "));

        assertEquals("C", addedBay.bayName());
        assertEquals(5, addedBay.spots().size());

        when(bayRepository.findById(4L)).thenReturn(Optional.of(bay));
        when(parkingSpotRepository.existsByBay_BayIdAndSpotNumberIgnoreCase(4L, "06")).thenReturn(false);
        when(parkingSpotRepository.save(any(ParkingSpotEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0, ParkingSpotEntity.class));
        var addedSpot = garageService.addSpot(4L, new ParkingSpotCreateRequest(" 06 "));

        assertEquals("06", addedSpot.spotNumber());
        assertEquals(1, addedSpot.floorNumber());
    }

    @Test
    void refusesToDeactivateGarageWithActiveSessions() {
        GarageEntity garage = new GarageEntity("G1", "Garage", null, null);
        when(garageRepository.findById(7L)).thenReturn(Optional.of(garage));
        when(parkingSessionRepository
                .existsBySpot_Bay_Floor_Garage_GarageIdAndCheckOutTimeIsNull(7L)).thenReturn(true);

        assertThrows(ConflictException.class,
                () -> garageService.setGarageStatus(7L, GarageStatus.INACTIVE));
        assertEquals(GarageStatus.ACTIVE, garage.getStatus());
    }

    @Test
    void listsGarageSpotsWithActiveSessionDetails() {
        GarageEntity garage = new GarageEntity("G1", "Garage", null, null);
        FloorEntity floor = new FloorEntity(garage, 1, "Floor 1");
        garage.addFloor(floor);
        BayEntity bay = new BayEntity(floor, "A");
        floor.addBay(bay);
        ParkingSpotEntity spot = new ParkingSpotEntity(bay, "01");
        bay.addSpot(spot);
        when(garageRepository.findById(7L)).thenReturn(Optional.of(garage));
        when(parkingSessionRepository
                .findAllBySpot_Bay_Floor_Garage_GarageIdAndCheckOutTimeIsNullOrderByCheckInTimeDesc(7L))
                .thenReturn(List.of());
        when(parkingSpotRepository
                .findAllByBay_Floor_Garage_GarageIdOrderByBay_Floor_FloorNumberAscBay_BayNameAscSpotNumberAsc(7L))
                .thenReturn(List.of(spot));

        var spots = garageService.getSpots(7L);

        assertEquals(1, spots.size());
        assertEquals("A", spots.get(0).bayName());
        assertEquals("01", spots.get(0).spotNumber());
    }
}
