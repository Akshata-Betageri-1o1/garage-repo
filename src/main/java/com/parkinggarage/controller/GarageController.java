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
import com.parkinggarage.service.GarageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class GarageController {
    private final GarageService garageService;

    public GarageController(GarageService garageService) {
        this.garageService = garageService;
    }

    @GetMapping("/garages")
    public List<GarageResponse> getGarages() {
        return garageService.getGarages();
    }

    @GetMapping("/garages/{garageId}")
    public GarageResponse getGarage(@PathVariable Long garageId) {
        return garageService.getGarage(garageId);
    }

    @PostMapping("/garages")
    @ResponseStatus(HttpStatus.CREATED)
    public GarageResponse createGarage(@Valid @RequestBody GarageCreateRequest request) {
        return garageService.createGarage(request);
    }

    @PutMapping("/garages/{garageId}")
    public GarageResponse updateGarage(
            @PathVariable Long garageId, @Valid @RequestBody GarageUpdateRequest request) {
        return garageService.updateGarage(garageId, request);
    }

    @PatchMapping("/garages/{garageId}/status")
    public GarageResponse setGarageStatus(
            @PathVariable Long garageId, @Valid @RequestBody GarageStatusRequest request) {
        return garageService.setGarageStatus(garageId, request.status());
    }

    @PostMapping("/garages/{garageId}/floors")
    @ResponseStatus(HttpStatus.CREATED)
    public FloorResponse addFloor(
            @PathVariable Long garageId, @Valid @RequestBody FloorCreateRequest request) {
        return garageService.addFloor(garageId, request);
    }

    @PostMapping("/floors/{floorId}/bays")
    @ResponseStatus(HttpStatus.CREATED)
    public BayResponse addBay(@PathVariable Long floorId, @Valid @RequestBody BayCreateRequest request) {
        return garageService.addBay(floorId, request);
    }

    @PostMapping("/bays/{bayId}/spots")
    @ResponseStatus(HttpStatus.CREATED)
    public ParkingSpotResponse addSpot(
            @PathVariable Long bayId, @Valid @RequestBody ParkingSpotCreateRequest request) {
        return garageService.addSpot(bayId, request);
    }

    @GetMapping("/spots")
    public List<ParkingSpotResponse> getSpots(@RequestParam Long garageId) {
        return garageService.getSpots(garageId);
    }
}
