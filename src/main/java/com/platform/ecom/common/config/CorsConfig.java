package main.java.com.platform.ecom.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class CorsConfig {

    @Value("${app.cors.platform-origins}")
    private List<String> platformOrigins;

    @Value("${app.cors.store-origins}")
    private List<String> storeOrigins;

    @Value("${app.cors.storefront-origins}")
    private List<String> storefrontOrigins;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration config = new CorsConfiguration();

        List<String> allOrigins = new ArrayList<>();
        allOrigins.addAll(platformOrigins);
        allOrigins.addAll(storeOrigins);
        allOrigins.addAll(storefrontOrigins);

        config.setAllowedOrigins(allOrigins);

        config.setAllowedMethods(List.of(
                "GET", "POST", "PUT", "PATCH",
                "DELETE", "OPTIONS"
        ));

        config.setAllowedHeaders(List.of(
                "Authorization",
                "Content-Type",
                "Accept"
        ));

        config.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", config);

        return source;
    }
}
