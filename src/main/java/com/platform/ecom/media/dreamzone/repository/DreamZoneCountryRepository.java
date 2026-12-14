package com.platform.ecom.media.dreamzone.repository;

import com.platform.ecom.media.dreamzone.entity.DreamZoneCountry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DreamZoneCountryRepository extends JpaRepository<DreamZoneCountry, Long> {
    List<DreamZoneCountry> findAllByActiveTrueOrderByCountryNameAsc();
    Optional<DreamZoneCountry> findByIdAndActiveTrue(Long id);
    Optional<DreamZoneCountry> findByCountryNameIgnoreCaseAndActiveTrue(String countryName);
}
