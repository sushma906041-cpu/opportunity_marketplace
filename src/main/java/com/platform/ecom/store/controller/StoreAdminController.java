package main.java.com.platform.ecom.store.controller;

import jakarta.validation.Valid;
import main.java.com.platform.ecom.store.dto.StoreResponseDto;
import main.java.com.platform.ecom.store.dto.StoreUpdateRequestDto;
import main.java.com.platform.ecom.store.service.StoreAdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/store-admin")
@PreAuthorize("hasAuthority('ROLE_STORE_ADMIN')")
public class StoreAdminController {
    private final StoreAdminService storeAdminService;

    public StoreAdminController(StoreAdminService storeAdminService) {
        this.storeAdminService = storeAdminService;
    }

    // Get authenticated user's store
    @GetMapping("/current")
    public ResponseEntity<StoreResponseDto> getCurrentStore(
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        return ResponseEntity.ok(
                storeAdminService.getCurrentStore(userDetails)
        );
    }

    // Update authenticated user's store
    @PatchMapping("/current")
    public ResponseEntity<StoreResponseDto> updateCurrentStore(
            @Valid @RequestBody StoreUpdateRequestDto request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        return ResponseEntity.ok(
                storeAdminService.updateCurrentStore(
                        request,
                        userDetails
                )
        );
    }

}
