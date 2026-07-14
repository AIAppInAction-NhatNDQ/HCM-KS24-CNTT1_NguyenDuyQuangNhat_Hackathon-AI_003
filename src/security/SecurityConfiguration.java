package com.rikkei.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security configuration class.
 * Configures the filter chain, endpoint permissions, session management, and custom exception entry points.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    @Bean
    public JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint() {
        return new JwtAuthenticationEntryPoint();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // 1. Disable CSRF (Stateless API with JWT does not need CSRF protection)
            .csrf(csrf -> csrf.disable())
            
            // 2. Set session management to STATELESS
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            
            // 3. Configure endpoint authorization
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/login", "/api/auth/register").permitAll() // Public paths
                .anyRequest().authenticated()                                        // All other paths need authentication
            )
            
            // 4. Configure custom Exception Entry Point (handles requests with missing token)
            .exceptionHandling(exception -> exception
                .authenticationEntryPoint(jwtAuthenticationEntryPoint())
            );

        // 5. Add custom filters to the security chain in the precise order.
        // NOTE: We instantiate filters using 'new' instead of defining them as Spring Beans.
        // This is a crucial best practice in Spring Boot to prevent the filters from being 
        // registered automatically in the global Servlet Container filter chain, which would
        // cause them to execute twice per request.
        JwtAuthenticationFilter jwtFilter = new JwtAuthenticationFilter();
        ExceptionHandlerFilter exceptionFilter = new ExceptionHandlerFilter();

        // JwtAuthenticationFilter runs before the standard UsernamePasswordAuthenticationFilter
        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        
        // ExceptionHandlerFilter MUST run BEFORE JwtAuthenticationFilter to catch and handle 
        // any JWT parsing exceptions (like SignatureException or ExpiredJwtException)
        http.addFilterBefore(exceptionFilter, JwtAuthenticationFilter.class);

        return http.build();
    }
}
