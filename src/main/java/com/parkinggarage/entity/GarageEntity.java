package com.parkinggarage.entity;

import com.parkinggarage.enums.GarageStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "GARAGE", uniqueConstraints = @UniqueConstraint(name = "UK_GARAGE_CODE", columnNames = "GARAGE_CODE"))
@SequenceGenerator(name = "garageIdGenerator", sequenceName = "SEQ_GARAGE_ID", allocationSize = 1)
public class GarageEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "garageIdGenerator")
    @Column(name = "GARAGE_ID")
    private Long garageId;

    @Column(name = "GARAGE_CODE", nullable = false, length = 30)
    private String code;

    @Column(name = "GARAGE_NAME", nullable = false, length = 150)
    private String name;

    @Column(name = "ADDRESS", length = 500)
    private String address;

    @Column(name = "CITY", length = 100)
    private String city;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false, length = 20)
    private GarageStatus status = GarageStatus.ACTIVE;

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    @Column(name = "UPDATED_AT", nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "garage", cascade = CascadeType.PERSIST)
    private List<FloorEntity> floors = new ArrayList<>();

    protected GarageEntity() {
    }

    public GarageEntity(String code, String name, String address, String city) {
        this.code = code;
        this.name = name;
        this.address = address;
        this.city = city;
        this.status = GarageStatus.ACTIVE;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public void addFloor(FloorEntity floor) {
        floors.add(floor);
        floor.setGarage(this);
    }

    public Long getGarageId() { return garageId; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getCity() { return city; }
    public GarageStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public List<FloorEntity> getFloors() { return floors; }
    public void setCode(String code) { this.code = code; }
    public void setName(String name) { this.name = name; }
    public void setAddress(String address) { this.address = address; }
    public void setCity(String city) { this.city = city; }
    public void setStatus(GarageStatus status) { this.status = status; }
}
