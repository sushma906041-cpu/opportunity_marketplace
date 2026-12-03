package main.java.com.platform.ecom.payment.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import main.java.com.platform.ecom.store.entity.Store;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "store_payment_configs",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_payment_config_store",
                        columnNames = "store_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class StorePaymentConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false, unique = true)
    private Store store;

    @Column(nullable = false)
    private boolean codEnabled = true;

    @Column(nullable = false)
    private boolean manualPaymentEnabled = false;

    @Column(length = 1000)
    private String manualPaymentInstructions;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
