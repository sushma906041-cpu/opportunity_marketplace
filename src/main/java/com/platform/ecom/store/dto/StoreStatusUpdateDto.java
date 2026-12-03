package main.java.com.platform.ecom.store.dto;

import jakarta.validation.constraints.NotNull;
import main.java.com.platform.ecom.store.entity.StoreStatus;

public record StoreStatusUpdateDto (
    @NotNull(message = "Store status is required")
    StoreStatus status
){
}
