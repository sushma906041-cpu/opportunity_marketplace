package com.platform.ecom.website.website.access;


import com.platform.ecom.website.website_api_credential.security.WebsiteApiKeyFilter;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

@Component
public class WebsiteRequestResolver {

    public Long getWebsiteId(HttpServletRequest request) {

        Object value = request.getAttribute(
                WebsiteApiKeyFilter.WEBSITE_ID_ATTRIBUTE
        );

        if (!(value instanceof Long websiteId)) {
            throw new IllegalStateException(
                    "Website API credential was not authenticated."
            );
        }

        return websiteId;
    }
}
