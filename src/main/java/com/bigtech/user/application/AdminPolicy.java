package com.bigtech.user.application;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.bigtech.user.domain.model.Role;

/** Decides the role of a user from the configured list of administrator emails. */
public class AdminPolicy {

    private final Set<String> adminEmails;

    public AdminPolicy(final List<String> adminEmails) {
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
