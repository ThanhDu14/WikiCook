package com.wikicook.profile.port;

/**
 * What spec 011 asks of the recipe module when an account is deleted (FR-033, FR-034, research R11, 🕓 #6). Called inside the
 * deletion transaction: an exception rolls everything back. Published and archived recipes stay (their author becomes NULL
 * through the foreign key); {@code JdbcAuthoredRecipeCleanup} is the stand-in until spec 060 provides its own bean, which
 * also removes the pictures of the recipes it deletes.
 */
public interface AuthoredRecipeCleanupPort {

    /**
     * Deletes the user's recipes in {@code DRAFT}, {@code PENDING}, {@code REVISION_REQUESTED} and {@code REJECTED}, and the
     * open revisions ({@code DRAFT}, {@code PENDING}, {@code REVISION_REQUESTED}) of the recipes that stay.
     */
    void deleteUnpublished(long userId);
}
