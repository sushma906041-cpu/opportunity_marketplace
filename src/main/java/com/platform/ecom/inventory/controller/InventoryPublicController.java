package main.java.com.platform.ecom.inventory.controller;

import main.java.com.platform.ecom.inventory.dto.InventoryPublicResponseDto;
import main.java.com.platform.ecom.inventory.service.InventoryPublicService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public/stores/{storeKey}/products")
public class InventoryPublicController {
    private final InventoryPublicService inventoryPublicService;

    public InventoryPublicController(
            InventoryPublicService inventoryPublicService
    ) {
        this.inventoryPublicService = inventoryPublicService;
    }

    // CHECK PRODUCT AVAILABILITY
    @GetMapping("/{slug}/availability")
    public ResponseEntity<InventoryPublicResponseDto> checkAvailability(
            @PathVariable String storeKey,
            @PathVariable String slug
    ) {

        return ResponseEntity.ok(
                inventoryPublicService.checkAvailability(
                        storeKey,
                        slug
                )
        );
    }
}
