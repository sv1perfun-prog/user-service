package com.bigtech.user.infrastructure.security;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;

import com.bigtech.user.application.dto.GoogleProfile;
import com.bigtech.user.application.port.GoogleIdentityVerifier;
import com.bigtech.user.domain.exception.InvalidGoogleTokenException;

/**
 * Verifies Google ID tokens: the signature against Google's public keys, the issuer, the expiry
 * and that the token was issued for this application's client ID.
 */
@Component
class GoogleIdTokenVerifier implements GoogleIdentityVerifier {

    private static final String CLIENT_ID_PROPERTY = "${app.google.client-id}";
    private static final String JWK_SET_URI = "https://www.googleapis.com/oauth2/v3/certs";
    private static final List<String> ISSUERS = List.of("https://accounts.google.com", "accounts.google.com");
    private static final String EMAIL_CLAIM = "email";
    private static final String EMAIL_VERIFIED_CLAIM = "email_verified";
    private static final String NAME_CLAIM = "name";
    private static final String INVALID_TOKEN_ERROR = "invalid_token";
    private static final String BAD_ISSUER = "Token was not issued by Google";
    private static final String BAD_AUDIENCE = "Token was issued for another application";
    private static final String NOT_CONFIGURED = "Google sign-in is not configured";
    private static final String INVALID_TOKEN = "Invalid Google token";
    private static final String NO_EMAIL = "Google token has no email";

    private final String clientId;
    private final NimbusJwtDecoder decoder;

    GoogleIdTokenVerifier(@Value(CLIENT_ID_PROPERTY) final String clientId) {
        this.clientId = clientId.trim();
        // The public keys are downloaded on the first use, so startup does not need internet access.
        this.decoder = NimbusJwtDecoder.withJwkSetUri(JWK_SET_URI).build();
        this.decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                new JwtTimestampValidator(),
                issuerValidator(),
                audienceValidator(this.clientId)));
    }

    @Override
    public GoogleProfile verify(final String idToken) {
        if (clientId.isEmpty()) {
            throw new InvalidGoogleTokenException(NOT_CONFIGURED);
        }
        final Jwt jwt;
        try {
            jwt = decoder.decode(idToken);
        } catch (final JwtException e) {
            throw new InvalidGoogleTokenException(INVALID_TOKEN);
        }
        final String email = jwt.getClaimAsString(EMAIL_CLAIM);
        if (email == null || email.isBlank()) {
            throw new InvalidGoogleTokenException(NO_EMAIL);
        }
        return new GoogleProfile(
                jwt.getSubject(),
                email,
                Boolean.TRUE.equals(jwt.getClaimAsBoolean(EMAIL_VERIFIED_CLAIM)),
                jwt.getClaimAsString(NAME_CLAIM));
    }

    private static OAuth2TokenValidator<Jwt> issuerValidator() {
        return jwt -> jwt.getIssuer() != null && ISSUERS.contains(jwt.getIssuer().toString())
                ? OAuth2TokenValidatorResult.success()
                : OAuth2TokenValidatorResult.failure(new OAuth2Error(INVALID_TOKEN_ERROR, BAD_ISSUER, null));
    }

    private static OAuth2TokenValidator<Jwt> audienceValidator(final String expectedAudience) {
        return jwt -> jwt.getAudience().contains(expectedAudience)
                ? OAuth2TokenValidatorResult.success()
                : OAuth2TokenValidatorResult.failure(new OAuth2Error(INVALID_TOKEN_ERROR, BAD_AUDIENCE, null));
    }
}
