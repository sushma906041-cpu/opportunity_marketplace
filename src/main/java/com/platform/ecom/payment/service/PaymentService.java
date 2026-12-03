package main.java.com.platform.ecom.payment.service;

import lombok.RequiredArgsConstructor;
import main.java.com.platform.ecom.payment.dto.PublicPaymentOptionsDto;
import main.java.com.platform.ecom.payment.entity.StorePaymentConfig;
import main.java.com.platform.ecom.payment.repository.StorePaymentConfigRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final StorePaymentConfigRepository configRepository;

    @Transactional(readOnly = true)
    public PublicPaymentOptionsDto getPublicPaymentOptions(
            String storeKey) {

        StorePaymentConfig config = configRepository
                .findByStoreStoreKey(storeKey)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Payment configuration not found for store"
                        ));

        return new PublicPaymentOptionsDto(
                config.isCodEnabled(),
                config.isManualPaymentEnabled(),
                config.getManualPaymentInstructions()
        );
    }
}
