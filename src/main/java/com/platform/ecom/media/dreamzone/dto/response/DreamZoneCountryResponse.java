package com.platform.ecom.media.dreamzone.dto.response;

import java.math.BigDecimal;

public record DreamZoneCountryResponse(
        Long id,
        String countryName,
        BigDecimal stValue,
        BigDecimal under15Value,
        BigDecimal countryFactor,
        BigDecimal populationMillions
) {}
