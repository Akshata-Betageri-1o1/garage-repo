package com.parkinggarage;

import com.parkinggarage.common.exception.ConflictException;
import com.parkinggarage.dto.CheckInRequest;
import com.parkinggarage.dto.CheckOutRequest;
import com.parkinggarage.dto.GarageCreateRequest;
import com.parkinggarage.dto.GarageResponse;
import com.parkinggarage.service.GarageService;
import com.parkinggarage.service.ParkingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
class ParkingGarageIntegrationTest {
    @Autowired
    private GarageService garageService;

    @Autowired
    private ParkingService parkingService;

    @Test
    void createsRequiredGarageLayout() {
        var garage = createGarage();

        assertNotNull(garage.garageId());
        assertEquals(1, garage.floors().size());
        var floor = garage.floors().get(0);
        assertNotNull(floor.floorId());
        assertEquals(2, floor.bays().size());
        assertNotNull(floor.bays().get(0).bayId());
        assertEquals(5, floor.bays().get(0).spots().size());
        assertNotNull(floor.bays().get(0).spots().get(0).spotId());
        assertEquals(5, floor.bays().get(1).spots().size());
    }

    @Test
    void checksInAutomaticallyAndChecksOut() {
        var garage = createGarage();
        String licensePlate = uniqueLicensePlate();
        var checkedIn = parkingService.checkIn(
                new CheckInRequest(garage.garageId(), " " + licensePlate.toLowerCase() + " "));

        assertEquals(licensePlate, checkedIn.licensePlate());
        assertNotNull(checkedIn.sessionId());
        assertNotNull(checkedIn.spotNumber());
        assertNotNull(checkedIn.checkInTime());

        var checkedOut = parkingService.checkOut(new CheckOutRequest(garage.garageId(), licensePlate));
        assertNotNull(checkedOut.checkOutTime());
        assertEquals(checkedIn.spotNumber(), checkedOut.spotNumber());
    }

    @Test
    void rejectsVehicleWithAnActiveParkingSession() {
        var garage = createGarage();
        String licensePlate = uniqueLicensePlate();
        parkingService.checkIn(new CheckInRequest(garage.garageId(), licensePlate));

        assertThrows(ConflictException.class,
                () -> parkingService.checkIn(new CheckInRequest(garage.garageId(), licensePlate)));
    }

    @Test
    void refusesToDeactivateGarageWithActiveSessions() {
        var garage = createGarage();
        parkingService.checkIn(new CheckInRequest(garage.garageId(), uniqueLicensePlate()));

        assertThrows(ConflictException.class,
                () -> garageService.setGarageStatus(garage.garageId(),
                        com.parkinggarage.enums.GarageStatus.INACTIVE));
    }

    private GarageResponse createGarage() {
        String uniqueCode = "TEST-" + java.util.UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return garageService.createGarage(new GarageCreateRequest(
                uniqueCode, "Test Garage", null, null, 1));
    }

    private String uniqueLicensePlate() {
        return "T" + java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
    }
}
