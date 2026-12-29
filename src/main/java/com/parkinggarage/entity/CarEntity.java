package com.parkinggarage.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;

@Entity
@Table(name = "CAR", uniqueConstraints = @UniqueConstraint(
        name = "UK_CAR_LICENSE_PLATE", columnNames = "LICENSE_PLATE"))
@SequenceGenerator(name = "carIdGenerator", sequenceName = "SEQ_CAR_ID", allocationSize = 1)
public class CarEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "carIdGenerator")
    @Column(name = "CAR_ID")
    private Long carId;

    @Column(name = "LICENSE_PLATE", nullable = false, length = 30)
    private String licensePlate;

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    protected CarEntity() {
    }

    public CarEntity(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }

    public Long getCarId() { return carId; }
    public String getLicensePlate() { return licensePlate; }
    public Instant getCreatedAt() { return createdAt; }
}
