package com.winnerx0.test_rate_limiting_service.filter;

import com.winnerx0.test_rate_limiting_service.service.RateLimitService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

    private final RateLimitService rateLimitService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String userIP = request.getRemoteAddr();
        boolean isUserAllowed = rateLimitService.isAllowed(userIP);

        if(!isUserAllowed){
            ObjectMapper mapper = new ObjectMapper();

            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            mapper.writeValue(response.getWriter(), mapper.readTree("{\"error\": \"Too many requests\"}"));
            return;
        }
        filterChain.doFilter(request, response);
    }
}
