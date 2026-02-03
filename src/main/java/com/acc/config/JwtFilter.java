package com.acc.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtFilter.class);

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    public JwtFilter(JwtUtil jwtUtil, UserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");

        if (log.isDebugEnabled()) {
            log.debug("Processing request URI: {}", request.getRequestURI());
        }

        String token = extractToken(authHeader);
        String userName = extractUsername(token);

        // Primitive boolean evaluation for the condition
        boolean shouldAuthenticate = userName != null && SecurityContextHolder.getContext().getAuthentication() == null;

        if (shouldAuthenticate) {
            authenticateUser(request, token, userName);
        }

        filterChain.doFilter(request, response);
    }

    private String extractToken(String header) {
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }

    private String extractUsername(String token) {
        if (token == null) {
            return null;
        }
        try {
            return jwtUtil.extractUsername(token);
        } catch (Exception e) {
            log.warn("Failed to extract username from token: {}", e.getMessage());
            return null;
        }
    }

    private void authenticateUser(HttpServletRequest request, String token, String userName) {
        try {
            UserDetails userDetails = userDetailsService.loadUserByUsername(userName);

            // FIXED: Explicitly convert potential boxed Boolean to a primitive boolean.
            // This satisfies SonarQube's preference for primitive control flow expressions.
            Boolean isValid = jwtUtil.validateToken(token, userDetails);
            boolean isTokenValid = isValid != null && isValid;

            if (isTokenValid) {
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);

                if (log.isDebugEnabled()) {
                    log.debug("SecurityContextHolder populated for user: {}", userName);
                }
            }
        } catch (UsernameNotFoundException e) {
            log.error("User {} not found: {}", userName, e.getMessage());
        } catch (Exception e) {
            log.error("Authentication error for user {}: {}", userName, e.getMessage());
        }
    }
}