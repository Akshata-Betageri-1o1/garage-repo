package com.parkinggarage.controller;

import com.parkinggarage.dto.BayCreateRequest;
import com.parkinggarage.dto.BayResponse;
import com.parkinggarage.dto.FloorCreateRequest;
import com.parkinggarage.dto.FloorResponse;
import com.parkinggarage.dto.GarageCreateRequest;
import com.parkinggarage.dto.GarageResponse;
import com.parkinggarage.dto.GarageStatusRequest;
import com.parkinggarage.dto.GarageUpdateRequest;
import com.parkinggarage.dto.ParkingSpotCreateRequest;
import com.parkinggarage.dto.ParkingSpotResponse;
import com.parkinggarage.enums.GarageStatus;
import com.parkinggarage.service.GarageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GarageControllerTest {
    @Mock
    private GarageService garageService;

    @InjectMocks
    private GarageController controller;

    @Test
    void listsAndLoadsGarages() {
        GarageResponse garage = new GarageResponse(7L, "G7", "Garage 7", null, null,
                GarageStatus.ACTIVE, List.of());
        List<GarageResponse> garages = List.of(garage);
        when(garageService.getGarages()).thenReturn(garages);
        when(garageService.getGarage(7L)).thenReturn(garage);

        assertSame(garages, controller.getGarages());
        assertSame(garage, controller.getGarage(7L));
        verify(garageService).getGarages();
        verify(garageService).getGarage(7L);
    }

    @Test
    void delegatesGarageCreationUpdateAndStatus() {
        GarageResponse response = new GarageResponse(7L, "G7", "Garage 7", "1 Main St", "Seattle",
                GarageStatus.ACTIVE, List.of());
        GarageCreateRequest createRequest = new GarageCreateRequest("G7", "Garage 7", null, null, 1);
        GarageUpdateRequest updateRequest = new GarageUpdateRequest("G7", "Garage 7", "1 Main St", "Seattle");
        when(garageService.createGarage(createRequest)).thenReturn(response);
        when(garageService.updateGarage(7L, updateRequest)).thenReturn(response);
        when(garageService.setGarageStatus(7L, GarageStatus.INACTIVE)).thenReturn(response);

        assertSame(response, controller.createGarage(createRequest));
        assertSame(response, controller.updateGarage(7L, updateRequest));
        assertSame(response, controller.setGarageStatus(7L, new GarageStatusRequest(GarageStatus.INACTIVE)));
        verify(garageService).createGarage(createRequest);
        verify(garageService).updateGarage(7L, updateRequest);
        verify(garageService).setGarageStatus(7L, GarageStatus.INACTIVE);
    }

    @Test
    void delegatesFloorBayAndSpotOperations() {
        FloorResponse floor = new FloorResponse(12L, 2, "Floor 2", List.of());
        BayResponse bay = new BayResponse(13L, "C", List.of());
        ParkingSpotResponse spot = new ParkingSpotResponse(14L, 2, "C", "06", null, null, null);
        List<ParkingSpotResponse> spots = List.of(spot);
        FloorCreateRequest floorRequest = new FloorCreateRequest(2, "Floor 2");
        BayCreateRequest bayRequest = new BayCreateRequest("C");
        ParkingSpotCreateRequest spotRequest = new ParkingSpotCreateRequest("06");
        when(garageService.addFloor(7L, floorRequest)).thenReturn(floor);
        when(garageService.addBay(12L, bayRequest)).thenReturn(bay);
        when(garageService.addSpot(13L, spotRequest)).thenReturn(spot);
        when(garageService.getSpots(7L)).thenReturn(spots);

        assertSame(floor, controller.addFloor(7L, floorRequest));
        assertSame(bay, controller.addBay(12L, bayRequest));
        assertSame(spot, controller.addSpot(13L, spotRequest));
        assertSame(spots, controller.getSpots(7L));
        verify(garageService).addFloor(7L, floorRequest);
        verify(garageService).addBay(12L, bayRequest);
        verify(garageService).addSpot(13L, spotRequest);
        verify(garageService).getSpots(7L);
    }
}
