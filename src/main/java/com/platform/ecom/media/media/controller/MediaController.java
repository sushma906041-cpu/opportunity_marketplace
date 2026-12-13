package com.platform.ecom.media.media.controller;

import com.platform.ecom.media.media.dto.response.MediaResponseDto;
import com.platform.ecom.media.media.service.MediaService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/v1/media")
public class MediaController {

    private final MediaService mediaService;

    public MediaController(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MediaResponseDto> upload(
            @RequestAttribute("WEBSITE_ID") Long websiteId,
            Authentication authentication,
            @RequestParam("file") org.springframework.web.multipart.MultipartFile file
    ) throws IOException {

        return ResponseEntity.ok(
                mediaService.upload(websiteId, authentication, file)
        );
    }

    @GetMapping("/{mediaId}")
    public ResponseEntity<MediaResponseDto> getMedia(
            @RequestAttribute("WEBSITE_ID") Long websiteId,
            @PathVariable Long mediaId,
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                mediaService.getMedia(websiteId, mediaId, authentication)
        );
    }

    @GetMapping
    public ResponseEntity<List<MediaResponseDto>> getAllMedia(
            @RequestAttribute("WEBSITE_ID") Long websiteId,
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                mediaService.getAllMedia(websiteId, authentication)
        );
    }

    @GetMapping("/{mediaId}/download")
    public ResponseEntity<StreamingResponseBody> download(
            @RequestAttribute("WEBSITE_ID") Long websiteId,
            @PathVariable Long mediaId,
            Authentication authentication
    ) throws IOException {

        MediaService.MediaDownload download = mediaService.getDownload(
                websiteId,
                mediaId,
                authentication
        );

        StreamingResponseBody responseBody = outputStream -> {
            try (var inputStream = download.inputStream()) {
                StreamUtils.copy(inputStream, outputStream);
            }
        };

        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(download.fileName(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(download.contentType()))
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        disposition.toString()
                )
                .body(responseBody);
    }

    @DeleteMapping("/{mediaId}")
    public ResponseEntity<Void> delete(
            @RequestAttribute("WEBSITE_ID") Long websiteId,
            @PathVariable Long mediaId,
            Authentication authentication
    ) throws IOException {

        mediaService.delete(websiteId, mediaId, authentication);

        return ResponseEntity.noContent().build();
    }

    @GetMapping(
            "/public/opportunities/{opportunityId}/{mediaId}/download"
    )
    public ResponseEntity<StreamingResponseBody> downloadPublicOpportunityMedia(
            @RequestAttribute("WEBSITE_ID") Long websiteId,
            @PathVariable Long opportunityId,
            @PathVariable Long mediaId
    ) throws IOException {

        MediaService.MediaDownload download =
                mediaService.getPublicOpportunityDownload(
                        websiteId,
                        opportunityId,
                        mediaId
                );

        StreamingResponseBody responseBody = outputStream -> {
            try (var inputStream = download.inputStream()) {
                StreamUtils.copy(inputStream, outputStream);
            }
        };

        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(download.fileName(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(download.contentType()))
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        disposition.toString()
                )
                .body(responseBody);
    }
}
