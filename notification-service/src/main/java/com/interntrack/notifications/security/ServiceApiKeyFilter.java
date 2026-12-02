package com.interntrack.notifications.security;

import com.interntrack.notifications.config.NotificationProperties;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
public class ServiceApiKeyFilter extends OncePerRequestFilter {

    public static final String API_KEY_HEADER = "X-InternTrack-Service-Key";

    private final NotificationProperties properties;

    public ServiceApiKeyFilter(NotificationProperties properties) {
        this.properties = properties;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/actuator")
                || "OPTIONS".equalsIgnoreCase(request.getMethod());
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        if (!properties.isApiKeyConfigured()) {
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getOutputStream().write(
                    "{\"message\":\"NOTIFICATION_SERVICE_API_KEY is not configured\"}"
                            .getBytes(StandardCharsets.UTF_8));
            return;
        }

        String provided = request.getHeader(API_KEY_HEADER);
        if (provided == null || !provided.equals(properties.getApiKey())) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getOutputStream().write(
                    "{\"message\":\"Invalid or missing service API key\"}"
                            .getBytes(StandardCharsets.UTF_8));
            return;
        }

        filterChain.doFilter(request, response);
    }
}
