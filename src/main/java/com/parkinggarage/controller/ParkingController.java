package com.parkinggarage.controller;

import com.parkinggarage.common.exception.BadRequestException;
import com.parkinggarage.dto.CheckInRequest;
import com.parkinggarage.dto.CheckOutRequest;
import com.parkinggarage.dto.HistoryItemResponse;
import com.parkinggarage.dto.ParkingSessionResponse;
import com.parkinggarage.service.ParkingService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/parking")
public class ParkingController {
    private final ParkingService parkingService;

    public ParkingController(ParkingService parkingService) {
        this.parkingService = parkingService;
    }

    @PostMapping("/check-in")
    @ResponseStatus(HttpStatus.CREATED)
    public ParkingSessionResponse checkIn(@Valid @RequestBody CheckInRequest request) {
        return parkingService.checkIn(request);
    }

    @PostMapping("/check-out")
    public ParkingSessionResponse checkOut(@Valid @RequestBody CheckOutRequest request) {
        return parkingService.checkOut(request);
    }

    @GetMapping("/active")
    public List<ParkingSessionResponse> getActiveSessions(@RequestParam Long garageId) {
        return parkingService.getActiveSessions(garageId);
    }

    @GetMapping("/history")
    public List<HistoryItemResponse> getHistory(
            @RequestParam(required = false) Long garageId,
            @RequestParam(required = false) String licensePlate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant fromTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant toTime,
            @RequestParam(defaultValue = "500") int limit) {
        if (limit < 1 || limit > 1000) {
            throw new BadRequestException("limit must be between 1 and 1000");
        }
        return parkingService.getHistory(garageId, licensePlate, fromTime, toTime, limit);
    }
}
