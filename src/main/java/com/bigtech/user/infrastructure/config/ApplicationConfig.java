package com.bigtech.user.infrastructure.config;

import java.time.Duration;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.bigtech.user.application.AdminPolicy;
import com.bigtech.user.application.AuthService;
import com.bigtech.user.application.DefaultAuthService;
import com.bigtech.user.application.DefaultEmailTokenService;
import com.bigtech.user.application.DefaultEmailVerificationService;
import com.bigtech.user.application.DefaultPasswordService;
import com.bigtech.user.application.EmailTokenService;
import com.bigtech.user.application.EmailVerificationService;
import com.bigtech.user.application.PasswordService;
import com.bigtech.user.application.port.AccessTokenProvider;
import com.bigtech.user.application.port.EmailNotifier;
import com.bigtech.user.application.port.GoogleIdentityVerifier;
import com.bigtech.user.application.port.PasswordHasher;
import com.bigtech.user.domain.repository.EmailTokenRepository;
import com.bigtech.user.domain.repository.UserRepository;

/**
 * Registers the plain Java services of the {@code application} layer as beans. The application
 * layer itself knows nothing about Spring, so all wiring and configuration values live here.
 */
@Configuration
public class ApplicationConfig {

    private static final String ADMIN_EMAILS_PROPERTY = "${app.auth.admin-emails}";
    private static final String VERIFICATION_TTL_PROPERTY = "${app.auth.email-verification-ttl-hours}";
    private static final String RESET_TTL_PROPERTY = "${app.auth.password-reset-ttl-minutes}";

    @Bean
    AdminPolicy adminPolicy(@Value(ADMIN_EMAILS_PROPERTY) final List<String> adminEmails) {
        return new AdminPolicy(adminEmails);
    }

    @Bean
    EmailTokenService emailTokenService(final EmailTokenRepository tokens,
                                        @Value(VERIFICATION_TTL_PROPERTY) final long verificationTtlHours,
                                        @Value(RESET_TTL_PROPERTY) final long resetTtlMinutes) {
        return new DefaultEmailTokenService(tokens,
                Duration.ofHours(verificationTtlHours),
                Duration.ofMinutes(resetTtlMinutes));
    }

    @Bean
    EmailVerificationService emailVerificationService(final UserRepository users,
                                                      final EmailTokenService emailTokens,
                                                      final EmailNotifier notifier) {
        return new DefaultEmailVerificationService(users, emailTokens, notifier);
    }

    @Bean
    PasswordService passwordService(final UserRepository users,
                                    final EmailTokenService emailTokens,
                                    final EmailNotifier notifier,
                                    final PasswordHasher passwordHasher) {
        return new DefaultPasswordService(users, emailTokens, notifier, passwordHasher);
    }

    @Bean
    AuthService authService(final UserRepository users,
                            final AccessTokenProvider tokens,
                            final PasswordHasher passwordHasher,
                            final AdminPolicy adminPolicy,
                            final EmailVerificationService emailVerification,
                            final GoogleIdentityVerifier googleVerifier) {
        return new DefaultAuthService(users, tokens, passwordHasher, adminPolicy, emailVerification, googleVerifier);
    }
}
