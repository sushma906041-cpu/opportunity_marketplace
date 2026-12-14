package com.platform.ecom.media.dreamzone.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "dreamzone_country_master")
public class DreamZoneCountry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "country_name", nullable = false, unique = true, length = 120)
    private String countryName;

    @Column(name = "st_value", nullable = false, precision = 18, scale = 6)
    private BigDecimal stValue;

    @Column(name = "under_15_value", nullable = false, precision = 18, scale = 6)
    private BigDecimal under15Value;

    @Column(name = "country_factor", nullable = false, precision = 18, scale = 6)
    private BigDecimal countryFactor;

    @Column(name = "population_millions", nullable = false, precision = 18, scale = 6)
    private BigDecimal populationMillions;

    @Column(name = "source_sheet", nullable = false, length = 20)
    private String sourceSheet;

    @Column(name = "source_row", nullable = false, unique = true)
    private Integer sourceRow;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
