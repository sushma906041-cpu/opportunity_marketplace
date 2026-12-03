package main.java.com.platform.ecom.store.controller;

import jakarta.validation.Valid;
import main.java.com.platform.ecom.store.dto.StoreResponseDto;
import main.java.com.platform.ecom.store.dto.StoreStatusUpdateDto;
import main.java.com.platform.ecom.store.dto.StoreUpdateRequestDto;
import main.java.com.platform.ecom.store.service.StoreService;
import main.java.com.platform.ecom.store.dto.StoreCreateRequestDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/platform/stores")
@PreAuthorize("hasAuthority('ROLE_PLATFORM_ADMIN')")
public class StoreController {
      private final StoreService storeService;

    public StoreController(StoreService storeService) {
        this.storeService = storeService;
    }

    // Create new store
  /*  @PostMapping
    public ResponseEntity<StoreResponseDto> createStore(
            @Valid @RequestBody StoreCreateRequestDto request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        System.out.println("Started creating store... ");
        StoreResponseDto response =
                storeService.createStore(request, userDetails);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }  */

    @GetMapping("/test")
    public ResponseEntity<String> test() {
        System.out.println("PLATFORM STORE TEST REACHED");
        return ResponseEntity.ok("Platform store controller is working");
    }

    @PostMapping
    public ResponseEntity<StoreResponseDto> createStore(
            @Valid @RequestBody StoreCreateRequestDto request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        System.out.println("STORE CONTROLLER REACHED");
        System.out.println("USER: " + userDetails.getUsername());
        System.out.println("AUTHORITIES: " + userDetails.getAuthorities());

        StoreResponseDto response =
                storeService.createStore(request, userDetails);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

   /* @PostMapping
    public ResponseEntity<String> createStore(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        System.out.println("POST STORE CONTROLLER REACHED");

        System.out.println("USER: " + userDetails.getUsername());
        System.out.println("AUTHORITIES: " + userDetails.getAuthorities());

        return ResponseEntity.ok("POST controller working");
    }  */

    // Get all stores
    @GetMapping
    public ResponseEntity<List<StoreResponseDto>> getAllStores(
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        return ResponseEntity.ok(
                storeService.getAllStores(userDetails)
        );
    }

    // Get store by internal ID
    @GetMapping("/{id}")
    public ResponseEntity<StoreResponseDto> getStoreById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        return ResponseEntity.ok(
                storeService.getStoreById(id , userDetails)
        );
    }

    // Update store information
    @PatchMapping("/{id}")
    public ResponseEntity<StoreResponseDto> updateStore(
            @PathVariable Long id,
            @Valid @RequestBody StoreUpdateRequestDto request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        return ResponseEntity.ok(
                storeService.updateStore(id, request , userDetails)
        );
    }

    // Activate or suspend store
    @PatchMapping("/{id}/status")
    public ResponseEntity<StoreResponseDto> updateStoreStatus(
            @PathVariable Long id,
            @Valid @RequestBody StoreStatusUpdateDto request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        return ResponseEntity.ok(
                storeService.updateStoreStatus(id, request , userDetails)
        );
    }

}
