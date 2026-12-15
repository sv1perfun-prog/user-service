package com.bigtech.user.infrastructure.security;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.bigtech.user.application.AuthService;

/**
 * Reads "Authorization: Bearer &lt;token&gt;" and, if the token is valid, sets the user ID
 * as the authentication principal. Invalid or missing tokens are left unauthenticated.
 */
public class BearerTokenAuthenticationFilter extends OncePerRequestFilter {

    private static final String PREFIX = "Bearer ";
    private static final String USER_ROLE = "ROLE_USER";

    private final AuthService authService;

    public BearerTokenAuthenticationFilter(final AuthService authService) {
        this.authService = authService;
    }

    @Override
    protected void doFilterInternal(final HttpServletRequest request,
                                    final HttpServletResponse response,
                                    final FilterChain chain)
            throws ServletException, IOException {
        final String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith(PREFIX)) {
            authService.findUserIdByToken(header.substring(PREFIX.length()).trim())
                    .ifPresent(userId -> SecurityContextHolder.getContext().setAuthentication(
                            new UsernamePasswordAuthenticationToken(
                                    userId, null, List.of(new SimpleGrantedAuthority(USER_ROLE)))));
        }
        chain.doFilter(request, response);
    }
}
