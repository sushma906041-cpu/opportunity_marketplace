package com.platform.ecom.subscription.dto.platform;

import java.math.BigDecimal;

public record PlanFeatureResponse(
        Long id,
        String featureCode,
        String resourceCode,
        Long includedQuantity,
        String unit,
        Boolean overageAllowed,
        Long overageUnitSize,
        BigDecimal overageUnitPrice
) {
}
