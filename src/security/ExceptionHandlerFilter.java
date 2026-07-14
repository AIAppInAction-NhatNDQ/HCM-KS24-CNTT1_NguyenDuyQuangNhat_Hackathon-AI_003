package com.rikkei.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Filter responsible for catching any JWT or general exception thrown by downstream filters
 * (specifically JwtAuthenticationFilter) and formatting them into a standard JSON 401 response.
 * Placed BEFORE JwtAuthenticationFilter in the Spring Security filter chain.
 */
public class ExceptionHandlerFilter extends OncePerRequestFilter {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            // Delegate the request execution to the subsequent filters in the chain
            filterChain.doFilter(request, response);
        } catch (SignatureException e) {
            writeErrorResponse(response, "JWT signature does not match locally computed signature. Token might be altered.");
        } catch (ExpiredJwtException e) {
            writeErrorResponse(response, "JWT token has expired. Please log in again.");
        } catch (MalformedJwtException e) {
            writeErrorResponse(response, "Invalid JWT token structure.");
        } catch (UnsupportedJwtException e) {
            writeErrorResponse(response, "Unsupported JWT token format.");
        } catch (JwtException | IllegalArgumentException e) {
            writeErrorResponse(response, "JWT validation failed: " + e.getMessage());
        } catch (Exception e) {
            // General fallback to prevent server crashes and standard HTTP 500 HTML responses
            writeErrorResponse(response, "Internal authentication error: " + e.getMessage());
        }
    }

    /**
     * Helper method to write a standardized JSON response matching the required format.
     */
    private void writeErrorResponse(HttpServletResponse response, String message) throws IOException {
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        Map<String, Object> errorDetails = new LinkedHashMap<>();
        errorDetails.put("error", "UNAUTHORIZED");
        errorDetails.put("message", message);

        objectMapper.writeValue(response.getOutputStream(), errorDetails);
    }
}
