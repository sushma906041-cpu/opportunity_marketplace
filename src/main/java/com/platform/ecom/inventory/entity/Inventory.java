package main.java.com.platform.ecom.inventory.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import main.java.com.platform.ecom.product.entity.Product;

import java.time.LocalDateTime;

@Entity
@Table(name = "inventories")
@Getter
@Setter
@NoArgsConstructor
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "product_id",
            nullable = false,
            unique = true
    )
    private Product product;

    @Column(nullable = false)
    private Integer quantity = 0;

    @Column(nullable = false)
    private Integer reservedQuantity = 0;

    @Column(nullable = false)
    private Integer lowStockThreshold = 5;

    @Version
    private Long version;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Transient
    public Integer getAvailableQuantity() {
        return quantity - reservedQuantity;
    }

    @Transient
    public boolean isLowStock() {
        return getAvailableQuantity() <= lowStockThreshold;
    }

    @PrePersist
    @PreUpdate
    protected void updateTimestamp() {
        updatedAt = LocalDateTime.now();
    }
}
