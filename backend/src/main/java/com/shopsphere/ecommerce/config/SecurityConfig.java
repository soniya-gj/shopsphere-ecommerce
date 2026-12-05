
package com.shopsphere.ecommerce.config;

import com.shopsphere.ecommerce.security.JwtAuthenticationFilter;
import com.shopsphere.ecommerce.security.ShopSphereUserDetailsService;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final ShopSphereUserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;

    public SecurityConfig(
        JwtAuthenticationFilter jwtAuthenticationFilter,
        ShopSphereUserDetailsService userDetailsService,
        PasswordEncoder passwordEncoder
    ) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider =
            new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
        throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authenticationProvider(authenticationProvider())

            .authorizeHttpRequests(auth -> auth

                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers(
    "/swagger-ui/**",
    "/swagger-ui.html",
    "/v3/api-docs/**"
).permitAll()

                // Public authentication and actuator endpoints
                .requestMatchers(
                    "/api/v1/auth/register",
                    "/api/v1/auth/login",
                    "/actuator/health",
                    "/actuator/info"
                ).permitAll()

                // Public product review and rating endpoints
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/v1/products/*/reviews",
                    "/api/v1/products/*/rating"
                ).permitAll()

                // Admin-only product and category creation
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/v1/products",
                    "/api/v1/categories"
                ).hasRole("ADMIN")

                // Admin-only product and category updates
                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/v1/products/**",
                    "/api/v1/categories/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.PATCH,
                    "/api/v1/products/**",
                    "/api/v1/categories/**"
                ).hasRole("ADMIN")

                // Admin-only product and category deletion
                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/v1/products/**",
                    "/api/v1/categories/**"
                ).hasRole("ADMIN")

                // Authenticated customers and admins can create reviews
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/v1/products/*/reviews"
                ).hasAnyRole("CUSTOMER", "ADMIN")

                // Authenticated customers and admins can manage reviews
                .requestMatchers(
                    "/api/v1/reviews/**"
                ).hasAnyRole("CUSTOMER", "ADMIN")

                // Product and category browsing
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/v1/products",
                    "/api/v1/products/**",
                    "/api/v1/categories",
                    "/api/v1/categories/**"
                ).hasAnyRole("CUSTOMER", "ADMIN")

                // User profile, cart, wishlist, address and order APIs
                .requestMatchers(
                    "/api/v1/users/me",
                    "/api/v1/cart",
                    "/api/v1/cart/**",
                    "/api/v1/wishlist",
                    "/api/v1/wishlist/**",
                    "/api/v1/addresses",
                    "/api/v1/addresses/**",
                    "/api/v1/orders",
                    "/api/v1/orders/**",
                    "/api/v1/payments/**"
                ).hasAnyRole("CUSTOMER", "ADMIN")

                // Deny all unspecified endpoints
                .anyRequest().denyAll()
            )

            .exceptionHandling(exception -> exception
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "Access denied"
                    );
                })
            )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
