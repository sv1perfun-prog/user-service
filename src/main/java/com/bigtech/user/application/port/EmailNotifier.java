package com.bigtech.user.application.port;

/** Sends emails with one-time links. The token is the raw value that goes into the link. */
public interface EmailNotifier {

    void sendEmailVerification(String email, String fullName, String token);

    void sendPasswordReset(String email, String fullName, String token);
}
