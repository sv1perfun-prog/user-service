package com.bigtech.user.application;

/** Email address helpers. */
final class Emails {

    private Emails() {
    }

    static String normalize(final String email) {
        return email.trim().toLowerCase();
    }
}
