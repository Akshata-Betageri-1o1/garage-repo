package com.parkinggarage.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "BAY", uniqueConstraints = @UniqueConstraint(
        name = "UK_BAY_FLOOR_NAME", columnNames = {"FLOOR_ID", "BAY_NAME"}))
@SequenceGenerator(name = "bayIdGenerator", sequenceName = "SEQ_BAY_ID", allocationSize = 1)
public class BayEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "bayIdGenerator")
    @Column(name = "BAY_ID")
    private Long bayId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "FLOOR_ID", nullable = false)
    private FloorEntity floor;

    @Column(name = "BAY_NAME", nullable = false, length = 50)
    private String bayName;

    @OneToMany(mappedBy = "bay", cascade = CascadeType.PERSIST)
    private List<ParkingSpotEntity> spots = new ArrayList<>();

    protected BayEntity() {
    }

    public BayEntity(FloorEntity floor, String bayName) {
        this.floor = floor;
        this.bayName = bayName;
    }

    public void addSpot(ParkingSpotEntity spot) {
        spots.add(spot);
        spot.setBay(this);
    }

    public Long getBayId() { return bayId; }
    public FloorEntity getFloor() { return floor; }
    public String getBayName() { return bayName; }
    public List<ParkingSpotEntity> getSpots() { return spots; }
    public void setFloor(FloorEntity floor) { this.floor = floor; }
}
