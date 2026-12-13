package com.platform.ecom.website.website.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateWebsiteRequest {

    @NotBlank
    @Size(max = 150)
    private String websiteName;

    @NotBlank
    @Size(max = 255)
    private String domain;

    @Size(max = 500)
    private String description;

    // Optional: developer-created website.
    // For a website-owner-created website, this should be null.
    private Long createdByDeveloperId;
}
