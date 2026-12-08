package com.wikicook.profile.service;

import com.wikicook.auth.api.AccountGuard;
import com.wikicook.auth.api.BlockedEmails;
import com.wikicook.auth.api.ClosureTokens;
import com.wikicook.auth.api.ReauthService;
import com.wikicook.auth.service.AuthException;
import com.wikicook.common.media.MediaStorage;
import com.wikicook.profile.port.AuthoredRecipeCleanupPort;
import com.wikicook.profile.port.CooksnapCleanupPort;
import com.wikicook.profile.port.ProfileAuditPort;
import com.wikicook.profile.repository.AccountRowRepository;
import com.wikicook.profile.repository.AccountRowRepository.AccountRow;
import java.time.Duration;
import java.util.Map;
import java.util.OptionalLong;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Account deletion, all or nothing (spec 011 US4, FR-031 - FR-038, research R11). One {@code @Transactional} method per
 * door, the steps in a fixed order:
 *
 * <ol>
 * <li>the confirmation word, before anything costs anything ({@code CONFIRMATION_MISMATCH});
 * <li>the proof: a re-authentication in the last five minutes ({@link #deleteMine}) or the single-use closure token of a
 *     banned account ({@link #closeBanned}), which is consumed <em>inside</em> this transaction so that a failure below
 *     gives it back (US4-9);
 * <li>{@link AccountGuard}: a suspended account and the last Administrator are refused. It locks the Administrators, so
 *     it comes before the lock on this row (two Administrators would otherwise deadlock);
 * <li>the row is locked and its state read again: the state has to be the one of the door, or the account changed
 *     meanwhile ({@code ACCOUNT_STATE_CHANGED}, or {@code ACCOUNT_SUSPENDED});
 * <li>only for a banned account: the hash of the email goes on the block list (FR-037b);
 * <li>the audit entry {@code ACCOUNT_DELETED} (no email, only {@code banned});
 * <li>the two ports delete what a foreign key cannot (recipes in review, Cooksnaps and their files);
 * <li>{@code DELETE FROM users}: sessions, tokens, the dietary profile, meal plans and shopping lists follow by
 *     {@code CASCADE}; published and archived recipes and reviews lose their author;
 * <li>after the commit, the avatar file. A file that cannot be deleted is logged and left: the deletion is decided.
 * </ol>
 */
@Service
public class AccountDeletionService {

    static final String CONFIRMATION_WORD = "DELETE";
    static final Duration REAUTH_WINDOW = Duration.ofMinutes(5);
    static final String AUDIT_ACTION = "ACCOUNT_DELETED";

    private static final Logger log = LoggerFactory.getLogger(AccountDeletionService.class);

    private final ReauthService reauth;
    private final ClosureTokens closureTokens;
    private final AccountGuard guard;
    private final AccountRowRepository rows;
    private final BlockedEmails blockedEmails;
    private final ProfileAuditPort audit;
    private final AuthoredRecipeCleanupPort recipes;
    private final CooksnapCleanupPort cooksnaps;
    private final MediaStorage storage;

    public AccountDeletionService(ReauthService reauth, ClosureTokens closureTokens, AccountGuard guard, AccountRowRepository rows,
            BlockedEmails blockedEmails, ProfileAuditPort audit, AuthoredRecipeCleanupPort recipes, CooksnapCleanupPort cooksnaps,
            MediaStorage storage) {
        this.reauth = reauth;
        this.closureTokens = closureTokens;
        this.guard = guard;
        this.rows = rows;
        this.blockedEmails = blockedEmails;
        this.audit = audit;
        this.recipes = recipes;
        this.cooksnaps = cooksnaps;
        this.storage = storage;
    }

    /** The door of an active account: bearer and a recent re-authentication. */
    @Transactional
    public void deleteMine(long userId, long sessionId, String confirmation) {
        requireConfirmation(confirmation);
        reauth.requireRecent(sessionId, REAUTH_WINDOW);
        delete(userId, false);
    }

    /** The door of a banned account: the closure token replaces the session and the re-authentication. */
    @Transactional
    public void closeBanned(String closureToken, String confirmation) {
        requireConfirmation(confirmation);
        OptionalLong user = closureTokens.consume(closureToken);
        if (user.isEmpty()) {
            throw new ProfileException(ProfileErrorCode.TOKEN_INVALID);
        }
        delete(user.getAsLong(), true);
    }

    private void delete(long userId, boolean banned) {
        guard.assertSelfDeletionAllowed(userId);
        AccountRow row = rows.lockById(userId).orElseThrow(() -> new ProfileException(ProfileErrorCode.USER_NOT_FOUND));
        checkState(row, banned);
        if (banned) {
            blockedEmails.block(row.email());
        }
        audit.record(userId, AUDIT_ACTION, Map.of("banned", banned));
        recipes.deleteUnpublished(userId);
        cooksnaps.deleteAll(userId);
        rows.delete(userId);
        deleteAvatarAfterCommit(row.avatarStorageKey());
    }

    private static void requireConfirmation(String confirmation) {
        if (!CONFIRMATION_WORD.equals(confirmation)) {
            throw new ProfileException(ProfileErrorCode.CONFIRMATION_MISMATCH);
        }
    }

    /** The state read under the lock has to be the state of the door; a suspension that began meanwhile is refused as such. */
    private static void checkState(AccountRow row, boolean banned) {
        if ("SUSPENDED".equals(row.status())) {
            throw AuthException.accountSuspended(null, null);
        }
        if (!(banned ? "BANNED" : "ACTIVE").equals(row.status())) {
            throw new ProfileException(ProfileErrorCode.ACCOUNT_STATE_CHANGED);
        }
    }

    private void deleteAvatarAfterCommit(String key) {
        if (key == null) {
            return;
        }
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            deleteAvatar(key);
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                deleteAvatar(key);
            }
        });
    }

    private void deleteAvatar(String key) {
        try {
            storage.delete(key);
        } catch (RuntimeException e) {
            log.error("Could not delete avatar file {} of a deleted account", key, e);
        }
    }
}
