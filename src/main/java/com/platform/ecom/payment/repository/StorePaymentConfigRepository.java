package main.java.com.platform.ecom.payment.repository;

import main.java.com.platform.ecom.payment.entity.StorePaymentConfig;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StorePaymentConfigRepository extends JpaRepository<StorePaymentConfig , Long> {

    Optional<StorePaymentConfig> findByStoreStoreKey(String storeKey);
}
