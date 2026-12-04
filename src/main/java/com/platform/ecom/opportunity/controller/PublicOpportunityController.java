package com.platform.ecom.opportunity.controller;

import com.platform.ecom.opportunity.dto.pub.OpportunityMediaResponseDto;
import com.platform.ecom.opportunity.dto.pub.OpportunityPublicResponseDto;
import com.platform.ecom.opportunity.service.OpportunityMediaService;
import com.platform.ecom.opportunity.service.PublicOpportunityService;

import lombok.RequiredArgsConstructor;

import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/public/opportunities")
@RequiredArgsConstructor

public class PublicOpportunityController {

    private final PublicOpportunityService publicOpportunityService;
    private final OpportunityMediaService opportunityMediaService;

    @GetMapping
    public ResponseEntity<Page<OpportunityPublicResponseDto>> getPublishedOpportunities(
            Pageable pageable
    ) {

        return ResponseEntity.ok(
                publicOpportunityService.getPublishedOpportunities(pageable)
        );
    }

    @GetMapping("/{opportunityId}")
    public ResponseEntity<OpportunityPublicResponseDto> getPublishedOpportunity(
            @PathVariable Long opportunityId
    ) {

        return ResponseEntity.ok(
                publicOpportunityService.getPublishedOpportunity(
                        opportunityId
                )
        );
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<OpportunityPublicResponseDto> getPublishedOpportunityBySlug(
            @PathVariable String slug
    ) {

        return ResponseEntity.ok(
                publicOpportunityService.getPublishedOpportunityBySlug(slug)
        );
    }

    // ---------------- AUTHENTICATED MEDIA ACCESS ----------------

    @GetMapping("/{opportunityId}/media")
    public ResponseEntity<List<OpportunityMediaResponseDto>> getOpportunityMedia(
            @PathVariable Long opportunityId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        return ResponseEntity.ok(
                opportunityMediaService.getOpportunityMedia(
                        opportunityId,
                        userDetails
                )
        );
    }

    @GetMapping("/{opportunityId}/media/{mediaId}/content")
    public ResponseEntity<InputStreamResource> downloadMedia(
            @PathVariable Long opportunityId,
            @PathVariable Long mediaId,
            @AuthenticationPrincipal UserDetails userDetails
    ) throws IOException {

        // The service checks the user's access before returning the file.
        List<OpportunityMediaResponseDto> mediaList =
                opportunityMediaService.getOpportunityMedia(
                        opportunityId,
                        userDetails
                );

        OpportunityMediaResponseDto media = mediaList.stream()
                .filter(item -> item.id().equals(mediaId))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Media file not found.")
                );

        InputStreamResource resource =
                opportunityMediaService.downloadMedia(
                        opportunityId,
                        mediaId,
                        userDetails
                );

        MediaType contentType = MediaType.APPLICATION_OCTET_STREAM;

        if (media.contentType() != null) {
            try {
                contentType = MediaType.parseMediaType(media.contentType());
            } catch (IllegalArgumentException ignored) {
                // Keep application/octet-stream for an invalid stored type.
            }
        }

        ContentDisposition disposition =
                media.mediaType().name().equals("IMAGE")
                        ? ContentDisposition.inline()
                          .filename(media.originalFileName())
                          .build()
                        : ContentDisposition.attachment()
                          .filename(media.originalFileName())
                          .build();

        return ResponseEntity.ok()
                .contentType(contentType)
                .contentLength(media.fileSize())
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        disposition.toString()
                )
                .body(resource);
    }
}
