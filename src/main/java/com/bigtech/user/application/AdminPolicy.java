package com.bigtech.user.application;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.bigtech.user.domain.model.Role;

/** Decides the role of a user from the configured list of administrator emails. */
@Component
public class AdminPolicy {

    private static final String ADMIN_EMAILS_PROPERTY = "${app.auth.admin-emails}";

    private final Set<String> adminEmails;

    public AdminPolicy(@Value(ADMIN_EMAILS_PROPERTY) final List<String> adminEmails) {
        this.adminEmails = adminEmails.stream()
                .map(email -> email.trim().toLowerCase())
                .filter(email -> !email.isEmpty())
                .collect(Collectors.toUnmodifiableSet());
    }

    /** The email must already be normalized (trimmed, lower case). */
    public Role roleFor(final String normalizedEmail) {
        return adminEmails.contains(normalizedEmail) ? Role.ADMIN : Role.USER;
    }
}
