package com.rikkei.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Handles unauthorized access attempts (e.g., when no token is provided for a protected route).
 * Spring Security's ExceptionTranslationFilter catches InsufficientAuthenticationException and
 * delegates the response generation to this entry point.
 */
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException, ServletException {
        
        // Ensure the response is written as JSON with 401 Unauthorized status
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        // Standard JSON error format requested: {"error": "UNAUTHORIZED", "message": "<Chi tiết thông báo lỗi>"}
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", "UNAUTHORIZED");
        
        // If a specific JWT parsing error was set in the request context, use it; otherwise, use the default auth exception message
        String exceptionMessage = (String) request.getAttribute("jwt_exception_message");
        if (exceptionMessage == null) {
            exceptionMessage = "Full authentication is required to access this resource. " + authException.getMessage();
        }
        body.put("message", exceptionMessage);

        objectMapper.writeValue(response.getOutputStream(), body);
    }
}
