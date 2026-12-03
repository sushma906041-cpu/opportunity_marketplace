package main.java.com.platform.ecom.auth.config;

import main.java.com.platform.ecom.auth.security.JwtAuthenticationFilter;
import main.java.com.platform.ecom.auth.service.CustomDetailsService;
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

                //Authntication part

                .authorizeHttpRequests(auth -> auth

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

                        // Public store resolution and storefront endpoints
                        .requestMatchers(
                                "/api/public/**"
                        ).permitAll()


                        // Platform admin endpoints
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/admin/auth/login"
                        ).permitAll()

                        // Protected platform admin APIs
                        .requestMatchers("/api/admin/auth/**")
                        .hasAuthority("ROLE_PLATFORM_ADMIN")

                        .requestMatchers("/api/platform/**")
                        .hasAuthority("ROLE_PLATFORM_ADMIN")

                        .requestMatchers("/api/admin/**")
                        .hasAuthority("ROLE_PLATFORM_ADMIN")




                        // Store admin endpoints
                                // Login must be public because the user has no JWT yet
                                .requestMatchers(HttpMethod.POST, "/api/store-admin/auth/login")
                                .permitAll()

                     // Authenticated store admin endpoints
                                .requestMatchers("/api/store-admin/auth/**")
                                .hasAuthority("ROLE_STORE_ADMIN")

                            // Other store admin endpoints
                                .requestMatchers("/api/store-admin/**")
                                .hasAuthority("ROLE_STORE_ADMIN")


                        // Customer endpoints
                        .requestMatchers(
                                "/api/customer/**"
                        ).hasAuthority("ROLE_CUSTOMER")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/products/**"
                        ).permitAll()

                        //product part
                        .requestMatchers("/api/public/**").permitAll()

                        //change password
                        .requestMatchers("/api/auth/change-password").authenticated()

                        .requestMatchers("/api/customer/**").hasRole("CUSTOMER")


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
