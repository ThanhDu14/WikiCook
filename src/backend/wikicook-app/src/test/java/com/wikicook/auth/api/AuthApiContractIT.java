package com.wikicook.auth.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.wikicook.auth.service.AuthErrorCode;
import com.wikicook.auth.service.AuthException;
import com.wikicook.common.security.AccountStatus;
import com.wikicook.common.security.Role;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Spec 010 T158: the interfaces of {@code com.wikicook.auth.api} that 011 calls (contracts/integration.md 2.2), through the
 * real beans: {@link AccountGuard}, {@link SessionControl}, {@link PasswordService}. {@code BlockedEmails} and
 * {@code ClosureTokens} have their own tests (T092, T157).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(AuthTestSupport.class)
class AuthApiContractIT extends AbstractPostgresIT {

    @Autowired
    AccountGuard guard;

    @Autowired
    SessionControl sessions;

    @Autowired
    PasswordService passwords;

    @Autowired
    AuthTestSupport support;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    TransactionTemplate transaction;

    @BeforeEach
    void setUp() {
        support.resetThrottle();
        // the other Administrators of earlier tests would hide the "last one" rule
        jdbc.update("UPDATE users SET role = 'MEMBER' WHERE role = 'ADMINISTRATOR'");
    }

    private void guardAllows(long userId) {
        transaction.executeWithoutResult(status -> guard.assertSelfDeletionAllowed(userId));
    }

    private AuthException guardRefuses(long userId) {
        return (AuthException) catchThrowable(() -> guardAllows(userId));
    }

    private static Throwable catchThrowable(Runnable action) {
        try {
            action.run();
            return null;
        } catch (RuntimeException e) {
            return e;
        }
    }

    // --- AccountGuard ----------------------------------------------------------------------------------------

    @Test
    @DisplayName("FR-023: a Member, a Contributor and a banned account may delete themselves; the guard says nothing")
    void ordinaryAccountsMayLeave() {
        guardAllows(support.createUser(Role.MEMBER, AccountStatus.ACTIVE, true));
        guardAllows(support.createUser(Role.CONTRIBUTOR, AccountStatus.ACTIVE, true));
        long banned = support.createUser(Role.MEMBER, AccountStatus.BANNED, true);
        support.sanction(banned, "spam", null);
        guardAllows(banned);
    }

    @Test
    @DisplayName("FR-026, 011 FR-037a: a suspended account is refused with ACCOUNT_SUSPENDED, the reason and endsAt")
    void suspendedIsRefused() {
        long id = support.createUser(Role.MEMBER, AccountStatus.SUSPENDED, true);
        Instant endsAt = Instant.now().plus(5, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS);
        support.sanction(id, "Spam", endsAt);

        AuthException refused = guardRefuses(id);

        assertThat(refused.code()).isEqualTo(AuthErrorCode.ACCOUNT_SUSPENDED);
        assertThat(refused.properties()).containsEntry("reason", "Spam");
        assertThat(refused.properties().get("endsAt")).isEqualTo(endsAt);
    }

    @Test
    @DisplayName("011 FR-037a: a suspension that has run out is closed first, then the account may leave")
    void expiredSuspensionIsClosed() {
        long id = support.createUser(Role.MEMBER, AccountStatus.SUSPENDED, true);
        support.sanction(id, "Spam", Instant.now().minus(1, ChronoUnit.HOURS));

        guardAllows(id);

        assertThat(jdbc.queryForObject("SELECT status FROM users WHERE id = ?", String.class, id)).isEqualTo("ACTIVE");
    }

    @Test
    @DisplayName("FR-023, 011 FR-037: the last active Administrator is refused with LAST_ADMINISTRATOR; with another one, not")
    void lastAdministrator() {
        long only = support.createUser(Role.ADMINISTRATOR, AccountStatus.ACTIVE, true);
        assertThat(guardRefuses(only).code()).isEqualTo(AuthErrorCode.LAST_ADMINISTRATOR);

        long second = support.createUser(Role.ADMINISTRATOR, AccountStatus.ACTIVE, true);
        guardAllows(only);
        guardAllows(second);

        // a suspended Administrator is not "active": the other one is the last again
        jdbc.update("UPDATE users SET status = 'SUSPENDED' WHERE id = ?", second);
        support.sanction(second, "x", Instant.now().plus(1, ChronoUnit.DAYS));
        assertThat(guardRefuses(only).code()).isEqualTo(AuthErrorCode.LAST_ADMINISTRATOR);
    }

    @Test
    @DisplayName("the guard locks rows, so it must run inside the transaction of the deletion")
    void needsTheCallersTransaction() {
        long id = support.createUser(Role.MEMBER, AccountStatus.ACTIVE, true);

        assertThatThrownBy(() -> guard.assertSelfDeletionAllowed(id)).isInstanceOf(RuntimeException.class);
    }

    // --- SessionControl --------------------------------------------------------------------------------------

    @Test
    @DisplayName("011 FR-028: revokeAllExcept keeps exactly one session and ends the others; other users are not touched")
    void revokeAllExcept() {
        long user = support.createUser(Role.MEMBER, AccountStatus.ACTIVE, true);
        long keep = support.session(user);
        long other1 = support.session(user);
        long other2 = support.session(user);
        long stranger = support.session(support.createUser(Role.MEMBER, AccountStatus.ACTIVE, true));

        transaction.executeWithoutResult(status -> sessions.revokeAllExcept(user, keep));

        assertThat(revoked(keep)).isFalse();
        assertThat(revoked(other1)).isTrue();
        assertThat(revoked(other2)).isTrue();
        assertThat(revoked(stranger)).isFalse();
    }

    @Test
    @DisplayName("revokeAll ends every session of the user")
    void revokeAll() {
        long user = support.createUser(Role.MEMBER, AccountStatus.ACTIVE, true);
        long a = support.session(user);
        long b = support.session(user);

        transaction.executeWithoutResult(status -> sessions.revokeAll(user));

        assertThat(revoked(a)).isTrue();
        assertThat(revoked(b)).isTrue();
    }

    @Test
    @DisplayName("revokeAllExcept takes part in the transaction of the caller: a rollback keeps every session")
    void revokeIsPartOfTheCallersTransaction() {
        long user = support.createUser(Role.MEMBER, AccountStatus.ACTIVE, true);
        long keep = support.session(user);
        long other = support.session(user);

        assertThatThrownBy(() -> transaction.executeWithoutResult(status -> {
            sessions.revokeAllExcept(user, keep);
            throw new IllegalStateException("the caller fails afterwards");
        })).isInstanceOf(IllegalStateException.class);

        assertThat(revoked(other)).isFalse();
    }

    private boolean revoked(long sessionId) {
        return jdbc.queryForObject("SELECT revoked_at IS NOT NULL FROM user_sessions WHERE id = ?", Boolean.class, sessionId);
    }

    // --- PasswordService -------------------------------------------------------------------------------------

    @Test
    @DisplayName("R3: validate applies the rules of FR-004 (length, a letter, a digit) and refuses the email as a password")
    void validate() {
        passwords.validate("Banhmi2026", "someone@example.com");

        assertThatThrownBy(() -> passwords.validate("short1", "someone@example.com"))
                .isInstanceOfSatisfying(AuthException.class, e -> {
                    assertThat(e.code()).isEqualTo(AuthErrorCode.VALIDATION_ERROR);
                    assertThat(e.properties().get("errors").toString()).contains("newPassword", "PASSWORD_TOO_SHORT");
                });
        assertThatThrownBy(() -> passwords.validate("onlyletters", "someone@example.com"))
                .isInstanceOfSatisfying(AuthException.class,
                        e -> assertThat(e.properties().get("errors").toString()).contains("PASSWORD_NO_DIGIT"));
        assertThatThrownBy(() -> passwords.validate("someone1@example.com", "someone1@example.com"))
                .isInstanceOfSatisfying(AuthException.class,
                        e -> assertThat(e.properties().get("errors").toString()).contains("PASSWORD_EQUALS_EMAIL"));
    }

    @Test
    @DisplayName("R3: hash uses the encoder of sign-in, so a password hashed here signs in")
    void hashMatchesTheSignInEncoder() {
        String email = AuthTestSupport.uniqueEmail();
        String password = "Banhmi" + UUID.randomUUID().toString().substring(0, 8) + "1";
        long user = support.createUser(Role.MEMBER, AccountStatus.ACTIVE, true);
        jdbc.update("UPDATE users SET email = ?, password_hash = ? WHERE id = ?", email, passwords.hash(password), user);

        assertThat(passwords.checkCurrent(user, password)).isTrue();
        assertThat(passwords.checkCurrent(user, password + "x")).isFalse();
    }
}
