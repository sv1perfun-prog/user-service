package com.bigtech.user.application.port;

import com.bigtech.user.application.dto.GoogleProfile;

/** Checks a Google ID token. */
public interface GoogleIdentityVerifier {

    /** Returns the profile in the token. Throws InvalidGoogleTokenException if the token is not valid. */
    GoogleProfile verify(String idToken);
}
