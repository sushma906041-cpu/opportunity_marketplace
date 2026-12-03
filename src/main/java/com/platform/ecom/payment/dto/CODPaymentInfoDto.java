package main.java.com.platform.ecom.payment.dto;

import java.math.BigDecimal;

public record CODPaymentInfoDto(

        BigDecimal orderTotal,

        BigDecimal advanceAmount,

        BigDecimal amountDueOnDelivery,

        BigDecimal shippingCharge,

        boolean advanceRequired
) {
}
