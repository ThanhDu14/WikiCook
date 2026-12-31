package com.wikicook.auth.service;

import com.wikicook.auth.domain.TokenPurpose;
import com.wikicook.auth.service.OneTimeTokenService.Issued;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * The 6-digit code of the verification e-mail (FR-005). It is stored on the row of the link sent in the same e-mail, so
 * using either one, or asking for a new e-mail, ends both. Six digits are easy to guess, therefore a code lives
 * {@link #CODE_TTL}, allows {@link #MAX_ATTEMPTS} tries, and only its keyed HMAC is stored.
 */
@Service
public class VerificationCodeService {

    static final Duration CODE_TTL = Duration.ofMinutes(10);
    static final int MAX_ATTEMPTS = 5;
    private static final int CODE_BOUND = 1_000_000;

    private final OneTimeTokenService tokens;
    private final EmailHasher hasher;
    private final JdbcTemplate jdbc;
    private final Clock clock;
    private final SecureRandom random = new SecureRandom();

    public VerificationCodeService(OneTimeTokenService tokens, EmailHasher hasher, JdbcTemplate jdbc, Clock clock) {
        this.tokens = tokens;
        this.hasher = hasher;
        this.jdbc = jdbc;
        this.clock = clock;
    }

    /** A new link and code; the earlier ones of this user stop working. */
    @Transactional
    public IssuedVerification issue(long userId) {
        Issued link = tokens.issue(userId, TokenPurpose.EMAIL_VERIFICATION, RegistrationService.VERIFICATION_TTL);
        String code = String.format("%06d", random.nextInt(CODE_BOUND));
        jdbc.update("UPDATE one_time_tokens SET code_hash = ?, code_expires_at = ? WHERE token_hash = ?",
                hasher.hashVerificationCode(userId, code), Timestamp.from(clock.instant().plus(CODE_TTL)),
                SessionService.hash(link.token()));
        return new IssuedVerification(link.token(), code, link.expiresAt());
    }

    /**
     * True when the code is right; it is then used up together with its link. Every call counts as a try, in one
     * conditional {@code UPDATE} that also locks the row, so parallel guesses cannot pass the limit. The caller must
     * commit after a false answer, or the try is not counted.
     */
    @Transactional
    public boolean consume(long userId, String code) {
        Instant now = clock.instant();
        List<Candidate> candidates = jdbc.query("""
                UPDATE one_time_tokens SET code_attempts = code_attempts + 1
                WHERE user_id = ? AND purpose = ? AND used_at IS NULL AND code_expires_at > ? AND code_attempts < ?
                RETURNING id, code_hash
                """, (rs, row) -> new Candidate(rs.getLong("id"), rs.getString("code_hash")), userId,
                TokenPurpose.EMAIL_VERIFICATION.name(), Timestamp.from(now), MAX_ATTEMPTS);
        byte[] given = hasher.hashVerificationCode(userId, code).getBytes(StandardCharsets.US_ASCII);
        for (Candidate candidate : candidates) {
            if (MessageDigest.isEqual(given, candidate.codeHash().getBytes(StandardCharsets.US_ASCII))) {
                jdbc.update("UPDATE one_time_tokens SET used_at = ? WHERE id = ?", Timestamp.from(now), candidate.id());
                return true;
            }
        }
        return false;
    }

    private record Candidate(long id, String codeHash) {
    }

    /** {@code expiresAt} is the expiry of the link; the code ends after {@link #CODE_TTL}. */
    public record IssuedVerification(String token, String code, Instant expiresAt) {
    }
}
