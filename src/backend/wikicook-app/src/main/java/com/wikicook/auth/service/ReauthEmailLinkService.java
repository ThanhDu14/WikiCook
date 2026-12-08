package com.wikicook.auth.service;

import com.wikicook.auth.api.AuditWriter;
import com.wikicook.auth.domain.TokenPurpose;
import com.wikicook.auth.domain.UserAccount;
import com.wikicook.auth.mail.LinkMailer;
import com.wikicook.auth.repository.UserAccountRepository;
import com.wikicook.auth.service.OneTimeTokenService.Bound;
import com.wikicook.auth.service.OneTimeTokenService.Issued;
import com.wikicook.common.security.AccountStatus;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Re-authentication of a Google-only account by a one-time link sent to the e-mail of the account (spec 010 FR-022b,
 * research R7; 011 FR-029, FR-031). Google returned no {@code auth_time} (T149b), so the proof is the mailbox.
 *
 * <ul>
 * <li><b>Asking</b> (bearer): only an active account with no password. The e-mail limit (FR-017, purpose
 *     {@code REAUTH_EMAIL}) is taken before a token is made. The token is tied to the session that asked.
 * <li><b>Confirming</b> (public, because the link may be opened in another browser): uses the token and stamps
 *     {@code user_sessions.reauthenticated_at} of the session in the token, which is what
 *     {@code ReauthService.requireRecent} reads. It creates no session. Every reason for a refusal is the same
 *     {@code TOKEN_INVALID}.
 * </ul>
 */
@Service
public class ReauthEmailLinkService {

    /** Research R7: short, like the closure link. */
    static final Duration LINK_TTL = Duration.ofMinutes(10);

    private final OneTimeTokenService tokens;
    private final UserAccountRepository users;
    private final EmailRequestLimiter limiter;
    private final EmailHasher hasher;
    private final LinkMailer mailer;
    private final AuditWriter audit;
    private final JdbcTemplate jdbc;
    private final Clock clock;
    private final TransactionTemplate transaction;

    public ReauthEmailLinkService(OneTimeTokenService tokens, UserAccountRepository users, EmailRequestLimiter limiter,
            EmailHasher hasher, LinkMailer mailer, AuditWriter audit, JdbcTemplate jdbc, Clock clock,
            TransactionTemplate transaction) {
        this.tokens = tokens;
        this.users = users;
        this.limiter = limiter;
        this.hasher = hasher;
        this.mailer = mailer;
        this.audit = audit;
        this.jdbc = jdbc;
        this.clock = clock;
        this.transaction = transaction;
    }

    /**
     * Mails a link to the account's own address.
     *
     * @throws AuthException 409 {@code REAUTH_PASSWORD_REQUIRED} for an account with a password; 429
     *     {@code EMAIL_RATE_LIMITED}
     */
    public void requestLink(long userId, long sessionId) {
        UserAccount user = users.findById(userId).orElseThrow(AuthException::unauthenticated);
        if (user.getPasswordHash() != null) {
            throw AuthException.reauthPasswordRequired();
        }
        if (user.getStatus() != AccountStatus.ACTIVE) {
            throw AuthException.accessDenied();
        }
        limiter.requireSlot(hasher.hash(user.getEmail()), TokenPurpose.REAUTH_EMAIL);
        transaction.executeWithoutResult(status -> {
            Issued link = tokens.issue(user.getId(), TokenPurpose.REAUTH_EMAIL, LINK_TTL, sessionId);
            mailer.sendReauth(user.getEmail(), user.getDisplayName(), link.token());
        });
    }

    /**
     * Uses the link and stamps the session that asked for it.
     *
     * @throws AuthException 410 {@code TOKEN_INVALID} when the link is wrong, used, expired, or its session or account
     *     is no longer usable
     */
    public void confirm(String token) {
        transaction.executeWithoutResult(status -> {
            Bound bound = tokens.consumeBound(token, TokenPurpose.REAUTH_EMAIL).filter(b -> b.sessionId() != null)
                    .orElseThrow(AuthException::tokenInvalid);
            Timestamp now = Timestamp.from(clock.instant());
            int stamped = jdbc.update("""
                    UPDATE user_sessions s SET reauthenticated_at = ?
                    FROM users u
                    WHERE s.id = ? AND s.user_id = ? AND u.id = s.user_id AND s.revoked_at IS NULL AND s.expires_at > ?
                      AND u.status = 'ACTIVE'
                    """, now, bound.sessionId(), bound.userId(), now);
            if (stamped != 1) {
                // rolls the use of the token back too; the link stays unusable for the same reason
                throw AuthException.tokenInvalid();
            }
            audit.write("REAUTH_EMAIL_CONFIRMED", bound.userId(), "USER", bound.userId(), Map.of());
        });
    }
}
