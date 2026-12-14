package com.platform.ecom.media.dreamzone.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record GenerateDreamZoneRequest(
        @NotNull Long countryId,
        @NotBlank @Size(max = 150) String stateName,
        @Size(max = 20) String stateIso,
        @Size(max = 150) String city,
        @NotNull @DecimalMin("0.000001") BigDecimal peopleMillions,
        @NotNull @DecimalMin("0.000001") BigDecimal srcVnItMillions
) {}
