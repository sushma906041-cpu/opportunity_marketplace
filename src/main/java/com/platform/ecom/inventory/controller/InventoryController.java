package main.java.com.platform.ecom.inventory.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import main.java.com.platform.ecom.inventory.dto.InventoryCreateDto;
import main.java.com.platform.ecom.inventory.dto.InventoryResponseDto;
import main.java.com.platform.ecom.inventory.dto.StockAdjustmentDto;
import main.java.com.platform.ecom.inventory.service.InventoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/store-admin/products/{productId}/inventory")
@PreAuthorize("hasAuthority('ROLE_STORE_ADMIN')")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    // Create inventory for a product
    @PostMapping
    public ResponseEntity<InventoryResponseDto> createInventory(
            @PathVariable Long productId,
            @Valid @RequestBody InventoryCreateDto request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        InventoryResponseDto response =
                inventoryService.createInventory(
                        productId,
                        request,
                        userDetails
                );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get inventory for a product
    @GetMapping
    public ResponseEntity<InventoryResponseDto> getInventory(
            @PathVariable Long productId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(
                inventoryService.getInventory(productId, userDetails)
        );
    }

    // Adjust stock quantity
    @PatchMapping("/adjust")
    public ResponseEntity<InventoryResponseDto> adjustStock(
            @PathVariable Long productId,
            @Valid @RequestBody StockAdjustmentDto request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(
                inventoryService.adjustStock(
                        productId,
                        request,
                        userDetails
                )
        );
    }
}
