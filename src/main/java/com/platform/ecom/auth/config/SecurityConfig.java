package com.platform.ecom.auth.config;

import com.platform.ecom.auth.security.JwtAuthenticationFilter;
import com.platform.ecom.auth.service.CustomDetailsService;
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
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;
    private final CustomDetailsService customDetailsService;

    public SecurityConfig(JwtAuthenticationFilter jwtFilter, CustomDetailsService customDetailsService) {
        this.jwtFilter = jwtFilter;
        this.customDetailsService = customDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(customDetailsService);

        provider.setPasswordEncoder(passwordEncoder());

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
                        // SELLER
                        // =========================

                        .requestMatchers("/api/seller/**")
                        .hasAuthority("ROLE_SELLER")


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
                        // BROKER
                        // =========================

                        .requestMatchers("/api/broker/**")
                        .hasAuthority("ROLE_BROKER")


                        // =========================
                        // GREEN INVESTOR
                        // =========================

                        .requestMatchers("/api/investor/**")
                        .hasAuthority("ROLE_GREEN_INVESTOR")


                        // =========================
                        // PASSWORD MANAGEMENT
                        // =========================

                        .requestMatchers("/api/auth/change-password")
                        .authenticated()


                        // =========================
                        // OTHER ENDPOINTS
                        // =========================

                        .anyRequest().authenticated()
                )

                .addFilterBefore(
                        jwtFilter,
                        UsernamePasswordAuthenticationFilter.class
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
