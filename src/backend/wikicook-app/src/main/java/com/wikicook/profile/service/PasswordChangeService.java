package com.wikicook.profile.service;

import com.wikicook.auth.api.PasswordService;
import com.wikicook.auth.api.ReauthService;
import com.wikicook.auth.api.SessionControl;
import com.wikicook.profile.dto.ChangePasswordRequest;
import com.wikicook.profile.dto.SetPasswordRequest;
import com.wikicook.profile.port.ProfileAuditPort;
import com.wikicook.profile.repository.UserCredentialRepository;
import com.wikicook.profile.repository.UserCredentialRepository.Credentials;
import java.text.Normalizer;
import java.time.Duration;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Change the password, or set the first one for an account that signs in with Google (spec 011 US3, FR-027 - FR-030,
 * research R10). The steps run in the order of the table of R10; the two things to keep in mind:
 *
 * <ul>
 * <li><b>No transaction while BCrypt runs.</b> Checking the current password ({@code PasswordService.checkCurrent}, which
 *     also keeps the counter of wrong passwords of FR-030) and hashing the new one happen before the short transaction
 *     that writes, so a connection is not held for the 200 - 300 ms of a hash and the counter is not rolled back with it.
 * <li><b>Two clicks at once end with one winner.</b> The write is {@code UPDATE … WHERE password_hash = :checked} (or
 *     {@code IS NULL} for the first password); the loser finds the hash changed and is refused.
 * </ul>
 *
 * <p>A change or a first password ends every other session and keeps this one (FR-028). The audit entry has no details.
 * Wrong passwords are answered with 422, not 401: the client refreshes and repeats a 401, which would send the password
 * twice and count two wrong tries.
 */
@Service
public class PasswordChangeService {

    static final Duration REAUTH_WINDOW = Duration.ofMinutes(5);

    private final UserCredentialRepository credentials;
    private final PasswordService passwords;
    private final ReauthService reauth;
    private final SessionControl sessions;
    private final ProfileAuditPort audit;
    private final TransactionTemplate transaction;

    public PasswordChangeService(UserCredentialRepository credentials, PasswordService passwords, ReauthService reauth,
            SessionControl sessions, ProfileAuditPort audit, TransactionTemplate transaction) {
        this.credentials = credentials;
        this.passwords = passwords;
        this.reauth = reauth;
        this.sessions = sessions;
        this.audit = audit;
        this.transaction = transaction;
    }

    /**
     * @throws ProfileException 409 {@code PASSWORD_NOT_SET}; 422 {@code INVALID_CURRENT_PASSWORD},
     *     {@code PASSWORD_SAME_AS_CURRENT}; 400 {@code VALIDATION_ERROR} for the rules and the confirmation
     * @throws com.wikicook.auth.service.AuthException 429 {@code PASSWORD_CHECK_LIMITED}
     */
    public void change(long userId, long sessionId, ChangePasswordRequest request) {
        Credentials account = credentials.find(userId).orElseThrow(() -> new ProfileException(ProfileErrorCode.USER_NOT_FOUND));
        String oldHash = account.passwordHash();
        if (oldHash == null) {
            throw new ProfileException(ProfileErrorCode.PASSWORD_NOT_SET);
        }
        if (!passwords.checkCurrent(userId, request.currentPassword())) {
            throw new ProfileException(ProfileErrorCode.INVALID_CURRENT_PASSWORD);
        }
        // the current password is right already: comparing the texts is enough, a second check would count a false failure
        if (nfc(request.newPassword()).equals(nfc(request.currentPassword()))) {
            throw new ProfileException(ProfileErrorCode.PASSWORD_SAME_AS_CURRENT);
        }
        String newHash = validatedHash(account.email(), request.newPassword(), request.confirmPassword());

        transaction.executeWithoutResult(status -> {
            if (!credentials.replaceHash(userId, oldHash, newHash)) {
                // the password changed since it was checked: what the caller typed is no longer the current password
                throw new ProfileException(ProfileErrorCode.INVALID_CURRENT_PASSWORD);
            }
            sessions.revokeAllExcept(userId, sessionId);
            audit.record(userId, "PASSWORD_CHANGED", Map.of());
        });
    }

    /**
     * @throws ProfileException 409 {@code PASSWORD_ALREADY_SET}; 400 {@code VALIDATION_ERROR}
     * @throws com.wikicook.auth.service.AuthException 403 {@code REAUTH_REQUIRED} without a re-authentication in the last
     *     five minutes (with Google for an account that has no password, spec 010 R7)
     */
    public void setInitial(long userId, long sessionId, SetPasswordRequest request) {
        Credentials account = credentials.find(userId).orElseThrow(() -> new ProfileException(ProfileErrorCode.USER_NOT_FOUND));
        if (account.passwordHash() != null) {
            throw new ProfileException(ProfileErrorCode.PASSWORD_ALREADY_SET);
        }
        reauth.requireRecent(sessionId, REAUTH_WINDOW);
        String newHash = validatedHash(account.email(), request.newPassword(), request.confirmPassword());

        transaction.executeWithoutResult(status -> {
            if (!credentials.setInitialHash(userId, newHash)) {
                throw new ProfileException(ProfileErrorCode.PASSWORD_ALREADY_SET);
            }
            sessions.revokeAllExcept(userId, sessionId);
            audit.record(userId, "PASSWORD_SET", Map.of());
        });
    }

    /** The rules of spec 010 and the confirmation, then the hash (BCrypt, outside any transaction). */
    private String validatedHash(String email, String newPassword, String confirmPassword) {
        passwords.validate(newPassword, email);
        if (!newPassword.equals(confirmPassword)) {
            throw ProfileException.invalid("confirmPassword", "PASSWORD_MISMATCH");
        }
        return passwords.hash(newPassword);
    }

    private static String nfc(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFC);
    }
}
