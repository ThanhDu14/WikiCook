package com.wikicook.auth.api;

/**
 * The rules of spec 010 that decide whether an account may delete itself (FR-023, FR-026; 011 FR-037, FR-037a). Called by
 * 011 inside its deletion transaction, before it locks the row of the user: the guard locks the active Administrators
 * (in id order, so two Administrators deleting themselves at once cannot deadlock) and that lock must last until the
 * deletion commits. Outside a transaction it fails.
 */
public interface AccountGuard {

    /**
     * @throws com.wikicook.auth.service.AuthException 403 {@code ACCOUNT_SUSPENDED} with {@code reason} and
     *     {@code endsAt} while a suspension runs (one that has run out is closed first); 409 {@code LAST_ADMINISTRATOR}
     *     for the only active Administrator. A banned account may leave (011 FR-037b).
     */
    void assertSelfDeletionAllowed(long userId);
}
