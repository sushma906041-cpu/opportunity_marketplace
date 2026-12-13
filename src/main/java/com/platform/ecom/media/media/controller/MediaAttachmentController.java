package com.platform.ecom.media.media.controller;


import com.platform.ecom.media.media.dto.request.AttachMediaRequest;
import com.platform.ecom.media.media.dto.response.MediaAttachmentResponseDto;
import com.platform.ecom.media.media.entity.MediaAttachmentType;
import com.platform.ecom.media.media.service.MediaAttachmentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/media/attachments")
public class MediaAttachmentController {

    private final MediaAttachmentService attachmentService;

    public MediaAttachmentController(
            MediaAttachmentService attachmentService
    ) {
        this.attachmentService = attachmentService;
    }

    @PostMapping
    public ResponseEntity<MediaAttachmentResponseDto> attach(
            @RequestAttribute("WEBSITE_ID") Long websiteId,
            Authentication authentication,
            @Valid @RequestBody AttachMediaRequest request
    ) {

        return ResponseEntity.ok(
                attachmentService.attach(
                        websiteId,
                        authentication,
                        request
                )
        );
    }

    @GetMapping
    public ResponseEntity<List<MediaAttachmentResponseDto>> getAttachments(
            @RequestAttribute("WEBSITE_ID") Long websiteId,
            Authentication authentication,
            @RequestParam MediaAttachmentType entityType,
            @RequestParam Long entityId
    ) {

        return ResponseEntity.ok(
                attachmentService.getAttachments(
                        websiteId,
                        authentication,
                        entityType,
                        entityId
                )
        );
    }

    @DeleteMapping("/{attachmentId}")
    public ResponseEntity<Void> detach(
            @RequestAttribute("WEBSITE_ID") Long websiteId,
            @PathVariable Long attachmentId,
            Authentication authentication
    ) {

        attachmentService.detach(
                websiteId,
                attachmentId,
                authentication
        );

        return ResponseEntity.noContent().build();
    }
}
