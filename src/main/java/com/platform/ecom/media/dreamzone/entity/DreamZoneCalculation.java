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
@Table(name = "dreamzone_calculations", indexes = {
        @Index(name = "idx_dz_calc_website_creator_created", columnList = "website_id, created_by_subject, created_at")
})
public class DreamZoneCalculation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "website_id", nullable = false)
    private Long websiteId;

    @Column(name = "created_by_subject", nullable = false, length = 180)
    private String createdBySubject;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "country_id", nullable = false)
    private DreamZoneCountry country;

    @Column(name = "state_name", nullable = false, length = 150)
    private String stateName;

    @Column(name = "state_iso", length = 20)
    private String stateIso;

    @Column(name = "city", length = 150)
    private String city;

    @Column(name = "people_millions", nullable = false, precision = 18, scale = 6)
    private BigDecimal peopleMillions;

    @Column(name = "src_vn_it_millions", nullable = false, precision = 18, scale = 6)
    private BigDecimal srcVnItMillions;

    // Workbook outputs: JWT!G1 and G2.
    @Column(name = "bb_price_eur", nullable = false, precision = 24, scale = 6)
    private BigDecimal bbPriceEur;

    @Column(name = "state_zone_vn_millions_eur", nullable = false, precision = 24, scale = 6)
    private BigDecimal stateZoneVnMillionsEur;

    // Workbook rows 11-14, columns B-F.
    @Column(name = "licence_eur_year", nullable = false, precision = 24, scale = 6)
    private BigDecimal licenceEurYear;
    @Column(name = "licence_contract_1_percent_eur", nullable = false, precision = 24, scale = 6)
    private BigDecimal licenceContract1PercentEur;
    @Column(name = "licence_bb_fee_point_1_percent_eur", nullable = false, precision = 24, scale = 6)
    private BigDecimal licenceBbFeePoint1PercentEur;
    @Column(name = "licence_fee_eur", nullable = false, precision = 24, scale = 6)
    private BigDecimal licenceFeeEur;
    @Column(name = "licence_bb_irr_percent", nullable = false, precision = 24, scale = 6)
    private BigDecimal licenceBbIrrPercent;

    @Column(name = "sale_rp_eur", nullable = false, precision = 24, scale = 6)
    private BigDecimal saleRpEur;
    @Column(name = "sale_contract_1_percent_eur", nullable = false, precision = 24, scale = 6)
    private BigDecimal saleContract1PercentEur;
    @Column(name = "sale_bb_fee_point_1_percent_eur", nullable = false, precision = 24, scale = 6)
    private BigDecimal saleBbFeePoint1PercentEur;
    @Column(name = "sale_fee_eur", nullable = false, precision = 24, scale = 6)
    private BigDecimal saleFeeEur;
    @Column(name = "sale_bb_irr_percent", nullable = false, precision = 24, scale = 6)
    private BigDecimal saleBbIrrPercent;

    @Column(name = "ii_srb_eur", nullable = false, precision = 24, scale = 6)
    private BigDecimal iiSrbEur;
    @Column(name = "ii_srb_contract_1_percent_eur", nullable = false, precision = 24, scale = 6)
    private BigDecimal iiSrbContract1PercentEur;
    @Column(name = "ii_srb_bb_fee_point_1_percent_eur", nullable = false, precision = 24, scale = 6)
    private BigDecimal iiSrbBbFeePoint1PercentEur;
    @Column(name = "ii_srb_fee_eur", nullable = false, precision = 24, scale = 6)
    private BigDecimal iiSrbFeeEur;
    @Column(name = "ii_srb_bb_irr_percent", nullable = false, precision = 24, scale = 6)
    private BigDecimal iiSrbBbIrrPercent;

    @Column(name = "jv_30_21_eur", nullable = false, precision = 24, scale = 6)
    private BigDecimal jv3021Eur;
    @Column(name = "jv_30_21_contract_1_percent_eur", nullable = false, precision = 24, scale = 6)
    private BigDecimal jv3021Contract1PercentEur;
    @Column(name = "jv_30_21_bb_fee_point_1_percent_eur", nullable = false, precision = 24, scale = 6)
    private BigDecimal jv3021BbFeePoint1PercentEur;
    @Column(name = "jv_30_21_fee_eur", nullable = false, precision = 24, scale = 6)
    private BigDecimal jv3021FeeEur;
    @Column(name = "jv_30_21_bb_irr_percent", nullable = false, precision = 24, scale = 6)
    private BigDecimal jv3021BbIrrPercent;

    // Snapshot the workbook assumptions used, so a later model change does not rewrite history.
    @Column(name = "assumption_j2", nullable = false, precision = 18, scale = 6)
    private BigDecimal assumptionJ2;
    @Column(name = "assumption_j3", nullable = false, precision = 18, scale = 6)
    private BigDecimal assumptionJ3;
    @Column(name = "assumption_j4", nullable = false, precision = 18, scale = 6)
    private BigDecimal assumptionJ4;
    @Column(name = "assumption_j5", nullable = false, precision = 18, scale = 6)
    private BigDecimal assumptionJ5;
    @Column(name = "assumption_j6", nullable = false, precision = 18, scale = 6)
    private BigDecimal assumptionJ6;
    @Column(name = "assumption_j7", nullable = false, precision = 18, scale = 6)
    private BigDecimal assumptionJ7;
    @Column(name = "assumption_j8", nullable = false, precision = 18, scale = 6)
    private BigDecimal assumptionJ8;
    @Column(name = "assumption_j9", nullable = false, precision = 18, scale = 6)
    private BigDecimal assumptionJ9;

    @Column(name = "model_version", nullable = false, length = 40)
    private String modelVersion = "JWT-2024-v1";

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
