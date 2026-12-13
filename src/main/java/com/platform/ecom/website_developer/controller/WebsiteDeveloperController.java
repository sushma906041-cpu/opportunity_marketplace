package com.platform.ecom.website_developer.controller;

import com.platform.ecom.website_developer.dto.CreateDeveloperRequest;
import com.platform.ecom.website_developer.dto.DeveloperResponse;
import com.platform.ecom.website_developer.dto.UpdateDeveloperRequest;
import com.platform.ecom.website_developer.dto.UpdateDeveloperStatusRequest;
import com.platform.ecom.website_developer.entity.DeveloperStatus;
import com.platform.ecom.website_developer.service.WebsiteDeveloperService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/v1/website-developers")
public class WebsiteDeveloperController {

    private final WebsiteDeveloperService developerService;

    public WebsiteDeveloperController(
            WebsiteDeveloperService developerService
    ) {
        this.developerService = developerService;
    }

    @PostMapping
    public ResponseEntity<DeveloperResponse> createDeveloper(
            @Valid @RequestBody CreateDeveloperRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(developerService.createDeveloper(request));
    }

    @GetMapping
    public ResponseEntity<List<DeveloperResponse>> getAllDevelopers() {

        return ResponseEntity.ok(
                developerService.getAllDevelopers()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponse> getDeveloperById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                developerService.getDeveloperById(id)
        );
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<DeveloperResponse>> getByStatus(
            @PathVariable DeveloperStatus status
    ) {
        return ResponseEntity.ok(
                developerService.getDevelopersByStatus(status)
        );
    }

    @GetMapping("/created-by/{platformOwnerId}")
    public ResponseEntity<List<DeveloperResponse>> getCreatedBy(
            @PathVariable Long platformOwnerId
    ) {
        return ResponseEntity.ok(
                developerService.getDevelopersCreatedBy(platformOwnerId)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponse> updateDeveloper(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDeveloperRequest request
    ) {
        return ResponseEntity.ok(
                developerService.updateDeveloper(id, request)
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<DeveloperResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDeveloperStatusRequest request
    ) {
        return ResponseEntity.ok(
                developerService.updateDeveloperStatus(id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivateDeveloper(
            @PathVariable Long id
    ) {
        developerService.deactivateDeveloper(id);

        return ResponseEntity.noContent().build();
    }
}
