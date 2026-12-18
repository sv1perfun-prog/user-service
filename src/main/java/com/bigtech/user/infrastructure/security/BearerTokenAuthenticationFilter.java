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

import com.bigtech.user.application.dto.AuthenticatedUser;
import com.bigtech.user.application.port.AccessTokenProvider;

/**
 * Reads "Authorization: Bearer &lt;token&gt;" and, if the token is valid, sets the user ID
 * and role as the authentication principal. Invalid or missing tokens are left unauthenticated.
 * The token is checked with the access token port only, so a request does not open a transaction.
 */
public class BearerTokenAuthenticationFilter extends OncePerRequestFilter {

    private static final String PREFIX = "Bearer ";
    private static final String ROLE_PREFIX = "ROLE_";

    private final AccessTokenProvider tokens;

    public BearerTokenAuthenticationFilter(final AccessTokenProvider tokens) {
        this.tokens = tokens;
    }

    @Override
    protected void doFilterInternal(final HttpServletRequest request,
                                    final HttpServletResponse response,
                                    final FilterChain chain)
            throws ServletException, IOException {
        final String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith(PREFIX)) {
            tokens.parse(header.substring(PREFIX.length()).trim())
                    .ifPresent(user -> SecurityContextHolder.getContext().setAuthentication(
                            new UsernamePasswordAuthenticationToken(
                                    user, null, List.of(authority(user)))));
        }
        chain.doFilter(request, response);
    }

    private static SimpleGrantedAuthority authority(final AuthenticatedUser user) {
        return new SimpleGrantedAuthority(ROLE_PREFIX + user.role().name());
    }
}
