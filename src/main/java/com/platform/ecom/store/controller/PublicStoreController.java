package main.java.com.platform.ecom.store.controller;

import main.java.com.platform.ecom.store.dto.StorePublicResponseDto;
import main.java.com.platform.ecom.store.service.StoreResolutionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public/stores")
public class PublicStoreController {

    private final StoreResolutionService storeResolutionService;

    public PublicStoreController(StoreResolutionService storeResolutionService) {
        this.storeResolutionService = storeResolutionService;
    }

    // Resolve public store identity
    @GetMapping("/{storeKey}")
    public ResponseEntity<StorePublicResponseDto> resolveStore(
            @PathVariable String storeKey
    ) {

        return ResponseEntity.ok(
                storeResolutionService.resolveStore(storeKey)
        );
    }
}
