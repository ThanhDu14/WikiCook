package com.wikicook.auth.api;

/**
 * Passwords for another module (011 R10): the same rules, the same encoder and the same counter of wrong passwords as
 * the sign-in side of spec 010. None of the methods holds a transaction while BCrypt runs (research R4).
 */
public interface PasswordService {

    /**
     * The rules of FR-004 and "not the email" (research R3).
     *
     * @throws com.wikicook.auth.service.AuthException 400 {@code VALIDATION_ERROR} with {@code errors[{field:
     *     "newPassword", code}]}
     */
    void validate(String password, String normalizedEmail);

    /** BCrypt through the bulkhead, with the encoder that sign-in compares against. */
    String hash(String password);

    /**
     * Whether {@code password} is the current password of the user. A wrong one is counted, together with the wrong ones
     * of {@code POST /auth/reauthenticate} and apart from sign-in; the right one clears the count (FR-022b, research
     * R17). An account without a password has nothing to guess: false, and nothing is counted.
     *
     * @throws com.wikicook.auth.service.AuthException 429 {@code PASSWORD_CHECK_LIMITED} with {@code retryAfterSeconds}
     *     after five wrong ones within 15 minutes, before any comparison
     */
    boolean checkCurrent(long userId, String password);
}
