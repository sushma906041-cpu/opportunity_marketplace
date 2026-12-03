package main.java.com.platform.ecom.inventory.dto;

public record InventoryPublicResponseDto(
        String productSlug,

        boolean inStock,

        Integer availableQuantity

) {
}
