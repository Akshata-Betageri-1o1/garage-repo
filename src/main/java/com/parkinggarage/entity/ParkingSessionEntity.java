package com.parkinggarage.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "PARKING_SESSION")
@SequenceGenerator(name = "parkingSessionIdGenerator", sequenceName = "SEQ_PARKING_SESSION_ID", allocationSize = 1)
public class ParkingSessionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "parkingSessionIdGenerator")
    @Column(name = "SESSION_ID")
    private Long sessionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "CAR_ID", nullable = false)
    private CarEntity car;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "SPOT_ID", nullable = false)
    private ParkingSpotEntity spot;

    @Column(name = "CHECK_IN_TIME", nullable = false)
    private Instant checkInTime;

    @Column(name = "CHECK_OUT_TIME")
    private Instant checkOutTime;

    protected ParkingSessionEntity() {
    }

    public ParkingSessionEntity(CarEntity car, ParkingSpotEntity spot) {
        this.car = car;
        this.spot = spot;
    }

    @PrePersist
    void onCreate() {
        if (checkInTime == null) checkInTime = Instant.now();
    }

    public Long getSessionId() { return sessionId; }
    public CarEntity getCar() { return car; }
    public ParkingSpotEntity getSpot() { return spot; }
    public Instant getCheckInTime() { return checkInTime; }
    public Instant getCheckOutTime() { return checkOutTime; }
    public void setCheckOutTime(Instant checkOutTime) { this.checkOutTime = checkOutTime; }
}
