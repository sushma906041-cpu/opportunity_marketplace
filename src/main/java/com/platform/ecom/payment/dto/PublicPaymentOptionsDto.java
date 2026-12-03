package main.java.com.platform.ecom.payment.dto;

public record PublicPaymentOptionsDto (
        boolean codEnabled,
        boolean manualPaymentEnabled,
        String manualPaymentInstructions
){}
