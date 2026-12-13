package com.platform.ecom.website.website.dto;

import com.platform.ecom.website.website.entity.WebsiteStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class WebsiteResponse {

    private Long id;
    private String websiteName;
    private String domain;
    private String description;

    private Long currentOwnerId;
    private String currentOwnerEmail;

    private Long createdByDeveloperId;

    private WebsiteStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
