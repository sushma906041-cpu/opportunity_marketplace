package com.platform.ecom.website.website_api_credential.security;

import com.platform.ecom.website.website_api_credential.service.WebsiteApiCredentialService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class WebsiteApiKeyFilter extends OncePerRequestFilter {

    public static final String WEBSITE_ID_ATTRIBUTE = "WEBSITE_ID";

    private final WebsiteApiCredentialService credentialService;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();

        return !(path.equals("/api/auth/register")
                || path.equals("/api/auth/verify-email")
                || path.equals("/api/auth/verify-otp")
                || (path.startsWith("/api/v1/websites/")
                && (path.contains("/categories")
                || path.contains("/opportunities"))));
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String apiKeyId = request.getHeader("X-API-KEY-ID");
        String secret = request.getHeader("X-API-SECRET");

        Long websiteId = credentialService.authenticateAndGetWebsiteId(
                apiKeyId,
                secret
        );

        if (websiteId == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"message\":\"Invalid or expired API credential\"}"
            );
            return;
        }

        request.setAttribute(WEBSITE_ID_ATTRIBUTE, websiteId);

        filterChain.doFilter(request, response);
    }
}
