package com.wikicook.profile.port;

/**
 * What spec 011 asks of the review module when an account is deleted (FR-035, research R11, 🕓 #4). Called inside the
 * deletion transaction: an exception rolls everything back. Reviews are not touched (they stay, anonymous, through
 * {@code reviews.user_id ON DELETE SET NULL}); the Cooksnaps are personal pictures and go, files included, which a foreign
 * key cannot do (and {@code cooksnaps.user_id} is {@code SET NULL}, so without this they would outlive the account).
 */
public interface CooksnapCleanupPort {

    /** Deletes every Cooksnap of the user, and their files once the transaction has committed. */
    void deleteAll(long userId);
}
