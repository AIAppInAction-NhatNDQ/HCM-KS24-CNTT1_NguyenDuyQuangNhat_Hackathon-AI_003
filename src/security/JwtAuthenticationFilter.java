package com.rikkei.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Collections;

/**
 * Filter responsible for validating JWT tokens in the Authorization header.
 * By design, it does not catch parsing/validation exceptions internally. Instead,
 * it lets them propagate up to {@link ExceptionHandlerFilter} to maintain architectural sanity.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    // A secure 256-bit key should be used for HMAC-SHA algorithms in production.
    // Minimum length for HS256 is 32 bytes (256 bits).
    private static final String SECRET_KEY = "rikkei_secret_key_super_secure_do_not_share_must_be_32_bytes_long";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            // Generate Key object using HMAC-SHA key bytes
            Key key = Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));
            
            // Modern JJWT 0.11.x API (parserBuilder). 
            // NOTE: If using JJWT 0.12.x, the syntax is:
            // Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload()
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            String username = claims.getSubject();

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                // In a real production application, you would load UserDetails using UserDetailsService:
                // UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);
                // And build authentication using userDetails.getAuthorities()
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        username, null, Collections.emptyList()
                );
                
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                
                // Store the authentication object in the SecurityContext
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        // Pass the request along the filter chain. If Jwts.parserBuilder() throws any exception,
        // it will bubble up and get handled by ExceptionHandlerFilter.
        filterChain.doFilter(request, response);
    }
}
