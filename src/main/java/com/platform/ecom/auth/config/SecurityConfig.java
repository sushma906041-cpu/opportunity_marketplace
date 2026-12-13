package com.platform.ecom.auth.config;

import com.platform.ecom.auth.security.JwtAuthenticationFilter;
import com.platform.ecom.auth.service.CustomDetailsService;
import com.platform.ecom.website.website_api_credential.security.WebsiteApiKeyFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;
    private final CustomDetailsService customDetailsService;
    private final WebsiteApiKeyFilter websiteApiKeyFilter;
    private final PasswordEncoder passwordEncoder;

    public SecurityConfig(JwtAuthenticationFilter jwtFilter, CustomDetailsService customDetailsService, WebsiteApiKeyFilter websiteApiKeyFilter, PasswordEncoder passwordEncoder) {
        this.jwtFilter = jwtFilter;
        this.customDetailsService = customDetailsService;
        this.websiteApiKeyFilter = websiteApiKeyFilter;
        this.passwordEncoder = passwordEncoder;
    }


    @Bean
    public DaoAuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(customDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration
    ) throws Exception {
        return configuration.getAuthenticationManager();
    }

   /* @Bean
    public UserDetailsService userDetailsService(){
        return new AuthService();
    }*/

    @Bean
    public FilterRegistrationBean<WebsiteApiKeyFilter>
    websiteApiKeyFilterRegistration(WebsiteApiKeyFilter filter) {

        FilterRegistrationBean<WebsiteApiKeyFilter> registration =
                new FilterRegistrationBean<>(filter);

        registration.setEnabled(false);
        return registration;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http
                .csrf(csrf -> csrf.disable())


                .cors(cors -> {})

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authenticationProvider(authenticationProvider())

                .authorizeHttpRequests(auth -> auth



                        // =========================
                        // AUTHENTICATION ENDPOINTS
                        // =========================

                        .requestMatchers(
                                "/api/auth/register",
                                "/api/auth/login",
                                "/api/auth/send-verification",
                                "/api/auth/verify-email",
                                "/api/auth/verify-otp",
                                "/api/auth/resend-otp",
                                "/api/auth/resend-verification",
                                "/api/auth/forgot-password",
                                "/api/auth/reset-password"
                        ).permitAll()


                        // =========================
                        // PUBLIC CATEGORIES
                        // =========================

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/categories/public",
                                "/api/v1/categories/public/**",
                                "/api/v1/opportunities/public",
                                "/api/v1/opportunities/public/**"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/public/categories",
                                "/api/public/categories/**"
                        ).permitAll()

                        // =========================
                        // PUBLIC CATEGORIES
                        // =========================

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/public/categories",
                                "/api/public/categories/**"
                        ).permitAll()




                        // =========================
                        // PUBLIC OPPORTUNITIES
                        // =========================

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/public/opportunities",
                                "/api/public/opportunities/**"
                        ).permitAll()


                        // =========================
                        // OPPORTUNITY MEDIA
                        // =========================

                        .requestMatchers(
                                "/api/public/opportunities/*/media",
                                "/api/public/opportunities/*/media/*/content"
                        ).authenticated()




                        // =========================
                        // ADMIN
                        // =========================
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/admin/auth/login",
                                "/api/admin/auth/register",
                                "/api/admin/auth/register/staff"
                        ).permitAll()


                        .requestMatchers("/api/admin/**")
                        .hasAnyAuthority(
                                "ROLE_ADMIN",
                                "ROLE_ADMIN_STAFF"
                        )



                        // =========================
                        // PLATFORM OWNER AUTHENTICATION
                        // =========================

                        .requestMatchers(
                                "/api/v1/platform/auth/login",
                                "/api/v1/platform/auth/verify-otp",
                                "/api/v1/platform/auth/verify-email",
                                "/api/v1/platform/auth/register"
                        ).permitAll()


                        // =========================
                        // PLATFORM OWNER MANAGEMENT
                        // =========================

                        .requestMatchers("/api/v1/platform/auth/me")
                        .authenticated()

                        .requestMatchers("/api/v1/platform/**")
                        .hasAuthority("ROLE_PLATFORM_OWNER")

                        // =========================
                        // PASSWORD MANAGEMENT
                        // =========================

                        .requestMatchers("/api/auth/change-password")
                        .authenticated()

                        // =========================
                        // WEBSITE DEVELOPER AUTHENTICATION
                        // =========================

                        .requestMatchers(
                                "/api/v1/website-developers/auth/login",
                                "/api/v1/website-developers/auth/verify-otp",
                                "/api/v1/website-developers/auth/verify-email",
                                "/api/v1/website-developers/auth/register"
                        ).permitAll()

                        // =========================
                        // WEBSITE DEVELOPER MANAGEMENT
                        // =========================

                        .requestMatchers("/api/v1/website-developers/auth/me")
                        .authenticated()

                        .requestMatchers("/api/v1/website-developers/**")
                        .hasAuthority("ROLE_PLATFORM_OWNER")


                        // =============================
                        // Website
                        // ==============================
                        .requestMatchers(HttpMethod.POST, "/api/v1/websites")
                        .hasAnyRole("WEBSITE_DEVELOPER", "WEBSITE_OWNER")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/v1/websites/*/transfer-ownership"
                        ).hasRole("WEBSITE_DEVELOPER")

                        // =========================
                        // OTHER ENDPOINTS
                        // =========================

                        .anyRequest().authenticated()
                )

                .addFilterBefore(
                        websiteApiKeyFilter,
                        UsernamePasswordAuthenticationFilter.class
                )
                .addFilterAfter(
                        jwtFilter,
                        WebsiteApiKeyFilter.class
                );

        return http.build();
    }

    //to prevent duplicate registarction
    @Bean
    FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(
            JwtAuthenticationFilter filter) {

        FilterRegistrationBean<JwtAuthenticationFilter> registration =
                new FilterRegistrationBean<>(filter);

        registration.setEnabled(false);
        return registration;
    }


}
