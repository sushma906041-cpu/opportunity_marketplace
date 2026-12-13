package com.platform.ecom.website.website.dto;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateWebsiteRequest {

    @Size(max = 150)
    private String websiteName;

    @Size(max = 255)
    private String domain;

    @Size(max = 500)
    private String description;
}
