package com.parkinggarage.entity;

import com.parkinggarage.enums.ParkingSpotStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "PARKING_SPOT", uniqueConstraints = @UniqueConstraint(
        name = "UK_SPOT_BAY_NUMBER", columnNames = {"BAY_ID", "SPOT_NUMBER"}))
@SequenceGenerator(name = "parkingSpotIdGenerator", sequenceName = "SEQ_PARKING_SPOT_ID", allocationSize = 1)
public class ParkingSpotEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "parkingSpotIdGenerator")
    @Column(name = "SPOT_ID")
    private Long spotId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "BAY_ID", nullable = false)
    private BayEntity bay;

    @Column(name = "SPOT_NUMBER", nullable = false, length = 30)
    private String spotNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false, length = 20)
    private ParkingSpotStatus status = ParkingSpotStatus.AVAILABLE;

    protected ParkingSpotEntity() {
    }

    public ParkingSpotEntity(BayEntity bay, String spotNumber) {
        this.bay = bay;
        this.spotNumber = spotNumber;
        this.status = ParkingSpotStatus.AVAILABLE;
    }

    public Long getSpotId() { return spotId; }
    public BayEntity getBay() { return bay; }
    public String getSpotNumber() { return spotNumber; }
    public ParkingSpotStatus getStatus() { return status; }
    public void setBay(BayEntity bay) { this.bay = bay; }
    public void setStatus(ParkingSpotStatus status) { this.status = status; }
}
