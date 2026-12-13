package com.platform.ecom.website_owner.controller;

import com.platform.ecom.website_owner.dto.RegisterWebsiteOwnerRequest;
import com.platform.ecom.website_owner.dto.UpdateWebsiteOwnerRequest;
import com.platform.ecom.website_owner.dto.UpdateWebsiteOwnerStatusRequest;
import com.platform.ecom.website_owner.dto.WebsiteOwnerResponse;
import com.platform.ecom.website_owner.service.WebsiteOwnerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/website-owners")
public class WebsiteOwnerController {

    private final WebsiteOwnerService ownerService;

    public WebsiteOwnerController(WebsiteOwnerService ownerService) {
        this.ownerService = ownerService;
    }

    @PostMapping("/register")
    public ResponseEntity<WebsiteOwnerResponse> registerOwner(
            @Valid @RequestBody RegisterWebsiteOwnerRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ownerService.registerOwner(request));
    }

    @GetMapping
    public ResponseEntity<List<WebsiteOwnerResponse>> getAllOwners() {

        return ResponseEntity.ok(
                ownerService.getAllOwners()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<WebsiteOwnerResponse> getOwnerById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                ownerService.getOwnerById(id)
        );
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<WebsiteOwnerResponse> getOwnerByEmail(
            @PathVariable String email
    ) {
        return ResponseEntity.ok(
                ownerService.getOwnerByEmail(email)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<WebsiteOwnerResponse> updateOwner(
            @PathVariable Long id,
            @Valid @RequestBody UpdateWebsiteOwnerRequest request
    ) {
        return ResponseEntity.ok(
                ownerService.updateOwner(id, request)
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<WebsiteOwnerResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateWebsiteOwnerStatusRequest request
    ) {
        return ResponseEntity.ok(
                ownerService.updateOwnerStatus(id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivateOwner(
            @PathVariable Long id
    ) {
        ownerService.deactivateOwner(id);

        return ResponseEntity.noContent().build();
    }
}
