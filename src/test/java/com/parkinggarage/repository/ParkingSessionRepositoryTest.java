package com.parkinggarage.repository;

import com.parkinggarage.entity.ParkingSessionEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ParkingSessionRepositoryTest {
    @Mock
    private ParkingSessionRepository parkingSessionRepository;

    @Test
    void delegatesSessionQueries() {
        ParkingSessionEntity session = new ParkingSessionEntity(null, null);
        List<ParkingSessionEntity> sessions = List.of(session);
        Instant from = Instant.parse("2026-01-01T00:00:00Z");
        Instant to = Instant.parse("2026-02-01T00:00:00Z");
        PageRequest page = PageRequest.of(0, 5);
        when(parkingSessionRepository.existsByCar_CarIdAndCheckOutTimeIsNull(6L)).thenReturn(true);
        when(parkingSessionRepository
                .existsBySpot_Bay_Floor_Garage_GarageIdAndCheckOutTimeIsNull(7L)).thenReturn(true);
        when(parkingSessionRepository.findActiveForUpdate("ABC123", 7L)).thenReturn(Optional.of(session));
        when(parkingSessionRepository.searchHistory(7L, "ABC", from, to, page)).thenReturn(sessions);
        when(parkingSessionRepository.findTop5BySpot_Bay_Floor_Garage_GarageIdOrderByCheckInTimeDesc(7L))
                .thenReturn(sessions);
        when(parkingSessionRepository
                .findAllBySpot_Bay_Floor_Garage_GarageIdAndCheckOutTimeIsNullOrderByCheckInTimeDesc(7L))
                .thenReturn(sessions);

        assertTrue(parkingSessionRepository.existsByCar_CarIdAndCheckOutTimeIsNull(6L));
        assertTrue(parkingSessionRepository.existsBySpot_Bay_Floor_Garage_GarageIdAndCheckOutTimeIsNull(7L));
        assertEquals(session, parkingSessionRepository.findActiveForUpdate("ABC123", 7L).orElseThrow());
        assertEquals(sessions, parkingSessionRepository.searchHistory(7L, "ABC", from, to, page));
        assertEquals(sessions, parkingSessionRepository
                .findTop5BySpot_Bay_Floor_Garage_GarageIdOrderByCheckInTimeDesc(7L));
        assertEquals(sessions, parkingSessionRepository
                .findAllBySpot_Bay_Floor_Garage_GarageIdAndCheckOutTimeIsNullOrderByCheckInTimeDesc(7L));

        verify(parkingSessionRepository).existsByCar_CarIdAndCheckOutTimeIsNull(6L);
        verify(parkingSessionRepository).existsBySpot_Bay_Floor_Garage_GarageIdAndCheckOutTimeIsNull(7L);
        verify(parkingSessionRepository).findActiveForUpdate("ABC123", 7L);
        verify(parkingSessionRepository).searchHistory(7L, "ABC", from, to, page);
        verify(parkingSessionRepository).findTop5BySpot_Bay_Floor_Garage_GarageIdOrderByCheckInTimeDesc(7L);
        verify(parkingSessionRepository)
                .findAllBySpot_Bay_Floor_Garage_GarageIdAndCheckOutTimeIsNullOrderByCheckInTimeDesc(7L);
    }
}
