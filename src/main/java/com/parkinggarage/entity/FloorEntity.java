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
@Table(name = "FLOOR", uniqueConstraints = @UniqueConstraint(
        name = "UK_FLOOR_GARAGE_NUMBER", columnNames = {"GARAGE_ID", "FLOOR_NUMBER"}))
@SequenceGenerator(name = "floorIdGenerator", sequenceName = "SEQ_FLOOR_ID", allocationSize = 1)
public class FloorEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "floorIdGenerator")
    @Column(name = "FLOOR_ID")
    private Long floorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "GARAGE_ID", nullable = false)
    private GarageEntity garage;

    @Column(name = "FLOOR_NUMBER", nullable = false)
    private Integer floorNumber;

    @Column(name = "FLOOR_NAME", length = 50)
    private String floorName;

    @OneToMany(mappedBy = "floor", cascade = CascadeType.PERSIST)
    private List<BayEntity> bays = new ArrayList<>();

    protected FloorEntity() {
    }

    public FloorEntity(GarageEntity garage, Integer floorNumber, String floorName) {
        this.garage = garage;
        this.floorNumber = floorNumber;
        this.floorName = floorName;
    }

    public void addBay(BayEntity bay) {
        bays.add(bay);
        bay.setFloor(this);
    }

    public Long getFloorId() { return floorId; }
    public GarageEntity getGarage() { return garage; }
    public Integer getFloorNumber() { return floorNumber; }
    public String getFloorName() { return floorName; }
    public List<BayEntity> getBays() { return bays; }
    public void setGarage(GarageEntity garage) { this.garage = garage; }
}
