package com.bigtech.user.application.port;

/** Hashes passwords and checks a raw password against a stored hash. */
public interface PasswordHasher {

    String hash(String rawPassword);

    boolean matches(String rawPassword, String passwordHash);
}
