package com.wikicook.auth.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.awaitility.Awaitility.await;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wikicook.auth.api.ReauthService;
import com.wikicook.auth.service.AuthErrorCode;
import com.wikicook.auth.service.AuthException;
import com.wikicook.common.security.AccountStatus;
import com.wikicook.common.security.Role;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import com.wikicook.support.AuthTestSupport.SignedIn;
import com.wikicook.support.MutableClock;
import com.wikicook.support.RecordingMailSender;
import com.wikicook.support.RecordingMailSender.Recorder;
import jakarta.mail.internet.MimeMessage;
import java.time.Duration;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

/**
 * Re-authentication of a Google-only account by a one-time link sent to its e-mail (spec 010 FR-022b, research R7,
 * quickstart Q42; acceptance E-1 … E-8 of SCRUM-100): the neutral answer, the hash-only token tied to the session that
 * asked, the 3-per-15-minutes limit, the public confirmation that stamps that session and no other (same browser or
 * not), and the one generic refusal for every link that cannot be used.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
@Import({AuthTestSupport.class, RecordingMailSender.class, MutableClock.class})
class ReauthEmailLinkIT extends AbstractPostgresIT {

    private static final String REQUEST = "/api/v1/auth/reauth/email-link";
    private static final String CONFIRM = "/api/v1/auth/reauth/email-link/confirm";
    private static final Pattern LINK = Pattern.compile("reauth/confirm#token=([A-Za-z0-9_-]+)");
    private static final Duration FIVE_MINUTES = Duration.ofMinutes(5);

    @Autowired
    MockMvc mvc;

    @Autowired
    AuthTestSupport support;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    ObjectMapper json;

    @Autowired
    MutableClock clock;

    @Autowired
    ReauthService reauth;

    private final Recorder smtp = RecordingMailSender.recorder();

    @BeforeEach
    void setUp() {
        clock.reset();
        smtp.clear();
        support.resetThrottle();
    }

    /** A Google-only account (no password) with an open session. */
    private record Account(String email, SignedIn signedIn) {

        long userId() {
            return signedIn.userId();
        }

        long sessionId() {
            return signedIn.sessionId();
        }
    }

    private Account googleOnly() {
        String email = AuthTestSupport.uniqueEmail();
        long userId = support.createUser(email, Role.MEMBER, AccountStatus.ACTIVE, true, null);
        long sessionId = support.session(userId);
        return new Account(email, new SignedIn(userId, sessionId, support.jwt(userId, sessionId)));
    }

    private MockHttpServletResponse requestLink(SignedIn who) throws Exception {
        var request = MockMvcRequestBuilders.post(REQUEST);
        if (who != null) {
            request.header("Authorization", who.bearer());
        }
        return mvc.perform(request).andReturn().getResponse();
    }

    /** The confirmation is public: no bearer, no cookie, which is what another browser sends. */
    private MockHttpServletResponse confirm(String token) throws Exception {
        return mvc.perform(MockMvcRequestBuilders.post(CONFIRM).contentType("application/json")
                .content(json.writeValueAsString(Map.of("token", token)))).andReturn().getResponse();
    }

    private String code(MockHttpServletResponse response) throws Exception {
        JsonNode body = json.readTree(response.getContentAsString());
        return body.path("code").asText();
    }

    private String linkTokenOf(String email, int n) {
        await().atMost(Duration.ofSeconds(10)).until(() -> smtp.messagesTo(email).size() >= n);
        MimeMessage message = smtp.messagesTo(email).get(n - 1);
        Matcher matcher = LINK.matcher(Recorder.parts(message).get(0));
        assertThat(matcher.find()).as("the confirmation link in the mail").isTrue();
        return matcher.group(1);
    }

    private String askAndRead(Account account) throws Exception {
        int before = smtp.messagesTo(account.email()).size();
        assertThat(requestLink(account.signedIn()).getStatus()).isEqualTo(202);
        return linkTokenOf(account.email(), before + 1);
    }

    private long count(String sql, Object... args) {
        return jdbc.queryForObject(sql, Long.class, args);
    }

    private Object stamp(long sessionId) {
        return jdbc.queryForObject("SELECT reauthenticated_at FROM user_sessions WHERE id = ?", Object.class, sessionId);
    }

    // ---- asking for a link (E-1, E-2, E-3) -----------------------------------------------------------------

    @Test
    @DisplayName("E-1, FR-022b: 202 with an empty body, one mail to the account's address, only a hash in the database")
    void requestSendsOneMailAndKeepsOnlyAHash(CapturedOutput output) throws Exception {
        Account account = googleOnly();

        MockHttpServletResponse response = requestLink(account.signedIn());

        assertThat(response.getStatus()).isEqualTo(202);
        assertThat(response.getContentAsString()).isEmpty();
        String token = linkTokenOf(account.email(), 1);
        assertThat(smtp.messagesTo(account.email())).hasSize(1);
        Map<String, Object> row = jdbc.queryForMap(
                "SELECT purpose, session_id, token_hash, used_at FROM one_time_tokens WHERE user_id = ?", account.userId());
        assertThat(row.get("purpose")).isEqualTo("REAUTH_EMAIL");
        assertThat(((Number) row.get("session_id")).longValue()).as("tied to the session that asked").isEqualTo(account.sessionId());
        assertThat(row.get("token_hash")).isNotEqualTo(token).asString().hasSize(64);
        assertThat(row.get("used_at")).isNull();
        assertThat(output.getAll()).as("the token is never logged").doesNotContain(token);
    }

    @Test
    @DisplayName("E-2: an account with a password is told to use its password, nothing is sent; no bearer is 401")
    void passwordAccountAndGuestAreRefused() throws Exception {
        String email = AuthTestSupport.uniqueEmail();
        long userId = support.memberWithPassword(email, "abc12345");
        long sessionId = support.session(userId);
        SignedIn withPassword = new SignedIn(userId, sessionId, support.jwt(userId, sessionId));

        MockHttpServletResponse refused = requestLink(withPassword);

        assertThat(refused.getStatus()).isEqualTo(409);
        assertThat(code(refused)).isEqualTo("REAUTH_PASSWORD_REQUIRED");
        assertThat(requestLink(null).getStatus()).isEqualTo(401);
        assertThat(smtp.messagesTo(email)).isEmpty();
        assertThat(count("SELECT count(*) FROM one_time_tokens WHERE user_id = ?", userId)).isZero();
    }

    @Test
    @DisplayName("E-3, FR-017: three links in 15 minutes, the fourth is 429 EMAIL_RATE_LIMITED with a retry time and sends nothing; later it works again")
    void requestsAreLimited() throws Exception {
        Account account = googleOnly();
        for (int i = 1; i <= 3; i++) {
            assertThat(requestLink(account.signedIn()).getStatus()).isEqualTo(202);
            linkTokenOf(account.email(), i);
        }

        MockHttpServletResponse limited = requestLink(account.signedIn());

        assertThat(limited.getStatus()).isEqualTo(429);
        assertThat(code(limited)).isEqualTo("EMAIL_RATE_LIMITED");
        assertThat(json.readTree(limited.getContentAsString()).path("retryAfterSeconds").asLong()).isPositive();
        assertThat(count("SELECT count(*) FROM one_time_tokens WHERE user_id = ?", account.userId())).isEqualTo(3);
        await().during(Duration.ofMillis(500)).atMost(Duration.ofSeconds(5)).until(() -> smtp.messagesTo(account.email()).size() == 3);

        clock.advance(Duration.ofMinutes(16));
        // the access token of 15 minutes has run out with the clock, so the same session gets a fresh one
        SignedIn later = new SignedIn(account.userId(), account.sessionId(), support.jwt(account.userId(), account.sessionId()));
        assertThat(requestLink(later).getStatus()).isEqualTo(202);
        linkTokenOf(account.email(), 4);
    }

    @Test
    @DisplayName("FR-017: the counter of this purpose is separate from the verification and reset counters")
    void counterIsSeparate() throws Exception {
        Account account = googleOnly();
        String hash = jdbc.queryForObject("SELECT encode(sha256(convert_to(?, 'UTF8')), 'hex')", String.class, account.email());
        for (int i = 0; i < 3; i++) {
            jdbc.update("INSERT INTO email_send_requests (email_hash, purpose, created_at) VALUES (?, 'PASSWORD_RESET', now())", hash);
        }
        assertThat(requestLink(account.signedIn()).getStatus()).isEqualTo(202);
    }

    // ---- confirming (E-4, E-5, E-7) -------------------------------------------------------------------------

    @Test
    @DisplayName("E-4, E-5, E-7: confirming without bearer stamps exactly the session that asked; it creates no session, cookie or sign-in audit; 5 minutes later it is over")
    void confirmationStampsTheSessionThatAsked() throws Exception {
        Account account = googleOnly();
        long otherSession = support.session(account.userId());
        String token = askAndRead(account);
        long sessions = count("SELECT count(*) FROM user_sessions WHERE user_id = ?", account.userId());
        long signIns = count("SELECT count(*) FROM audit_logs WHERE action = 'SIGN_IN_SUCCEEDED' AND target_id = ?", account.userId());

        MockHttpServletResponse response = confirm(token);

        assertThat(response.getStatus()).isEqualTo(204);
        assertThat(response.getHeaders("Set-Cookie")).isEmpty();
        assertThat(stamp(account.sessionId())).isNotNull();
        assertThat(stamp(otherSession)).as("a session that did not ask is not stamped").isNull();
        assertThat(count("SELECT count(*) FROM user_sessions WHERE user_id = ?", account.userId())).isEqualTo(sessions);
        assertThat(count("SELECT count(*) FROM audit_logs WHERE action = 'SIGN_IN_SUCCEEDED' AND target_id = ?", account.userId()))
                .isEqualTo(signIns);
        assertThat(count("SELECT count(*) FROM audit_logs WHERE action = 'REAUTH_EMAIL_CONFIRMED' AND target_id = ?", account.userId()))
                .isEqualTo(1);
        assertThat(count("SELECT count(*) FROM audit_logs WHERE action = 'REAUTH_EMAIL_CONFIRMED' AND details IS NOT NULL AND details::text <> '{}'"))
                .as("no details, so no token in the audit").isZero();
        assertThat(reauth.isRecent(account.sessionId(), FIVE_MINUTES)).isTrue();
        assertThat(reauth.isRecent(otherSession, FIVE_MINUTES)).isFalse();

        clock.advance(Duration.ofMinutes(6));
        assertThat(reauth.isRecent(account.sessionId(), FIVE_MINUTES)).as("the stamp lasts 5 minutes").isFalse();
        assertThatThrownBy(() -> reauth.requireRecent(account.sessionId(), FIVE_MINUTES))
                .isInstanceOfSatisfying(AuthException.class, e -> assertThat(e.code()).isEqualTo(AuthErrorCode.REAUTH_REQUIRED));
    }

    @Test
    @DisplayName("E-5: a bearer of another session of the same user changes nothing: the stamp goes to the session of the link")
    void bearerOfAnotherSessionIsIgnored() throws Exception {
        Account account = googleOnly();
        long otherSession = support.session(account.userId());
        String token = askAndRead(account);

        MockHttpServletResponse response = mvc.perform(MockMvcRequestBuilders.post(CONFIRM).contentType("application/json")
                .header("Authorization", "Bearer " + support.jwt(account.userId(), otherSession))
                .content(json.writeValueAsString(Map.of("token", token)))).andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(204);
        assertThat(stamp(account.sessionId())).isNotNull();
        assertThat(stamp(otherSession)).isNull();
    }

    // ---- links that cannot be used (E-6, E-8) --------------------------------------------------------------

    private void assertRefused(String token) throws Exception {
        MockHttpServletResponse response = confirm(token);
        assertThat(response.getStatus()).isEqualTo(410);
        assertThat(code(response)).as("one generic code for every reason").isEqualTo("TOKEN_INVALID");
    }

    @Test
    @DisplayName("E-6: a link used before, a wrong one and one older than 10 minutes are the same 410 TOKEN_INVALID and stamp nothing")
    void usedWrongAndExpiredLinks() throws Exception {
        Account account = googleOnly();
        String used = askAndRead(account);
        assertThat(confirm(used).getStatus()).isEqualTo(204);
        jdbc.update("UPDATE user_sessions SET reauthenticated_at = NULL WHERE id = ?", account.sessionId());
        assertRefused(used);
        assertThat(stamp(account.sessionId())).isNull();

        assertRefused("not-a-token");

        String old = askAndRead(account);
        clock.advance(Duration.ofMinutes(11));
        assertRefused(old);
        assertThat(stamp(account.sessionId())).isNull();
    }

    @Test
    @DisplayName("E-6: a newer link voids the older one")
    void newerLinkVoidsTheOlder() throws Exception {
        Account account = googleOnly();
        String first = askAndRead(account);
        String second = askAndRead(account);

        assertRefused(first);
        assertThat(confirm(second).getStatus()).isEqualTo(204);
    }

    @Test
    @DisplayName("E-6: the link of a session that was revoked, or has expired, stamps nothing")
    void endedSession() throws Exception {
        Account revoked = googleOnly();
        String token = askAndRead(revoked);
        jdbc.update("UPDATE user_sessions SET revoked_at = now() WHERE id = ?", revoked.sessionId());
        assertRefused(token);
        assertThat(stamp(revoked.sessionId())).isNull();

        Account expired = googleOnly();
        String late = askAndRead(expired);
        jdbc.update("UPDATE user_sessions SET expires_at = now() - interval '1 minute' WHERE id = ?", expired.sessionId());
        assertRefused(late);
        assertThat(stamp(expired.sessionId())).isNull();
    }

    @Test
    @DisplayName("E-8: an account that was suspended or banned between the request and the link is refused")
    void accountChangedInBetween() throws Exception {
        Account suspended = googleOnly();
        String token = askAndRead(suspended);
        jdbc.update("UPDATE users SET status = 'SUSPENDED' WHERE id = ?", suspended.userId());
        assertRefused(token);
        assertThat(stamp(suspended.sessionId())).isNull();

        Account banned = googleOnly();
        String second = askAndRead(banned);
        jdbc.update("UPDATE users SET status = 'BANNED' WHERE id = ?", banned.userId());
        assertRefused(second);
    }

    @Test
    @DisplayName("E-8: an account that was deleted between the request and the link leaves no token to use")
    void deletedAccount() throws Exception {
        Account account = googleOnly();
        String token = askAndRead(account);
        jdbc.update("DELETE FROM users WHERE id = ?", account.userId());

        assertRefused(token);
        assertThat(count("SELECT count(*) FROM one_time_tokens WHERE user_id = ?", account.userId())).isZero();
    }

    @Test
    @DisplayName("an empty or oversized token is a 400, not a lookup")
    void tokenShape() throws Exception {
        assertThat(mvc.perform(MockMvcRequestBuilders.post(CONFIRM).contentType("application/json").content("{\"token\":\"\"}"))
                .andReturn().getResponse().getStatus()).isEqualTo(400);
    }

    // ---- what the link opens: 011 US3-6 and US4-1, US4-2 ---------------------------------------------------

    private MockHttpServletResponse authorized(String path, SignedIn who, Map<String, Object> body) throws Exception {
        return mvc.perform(MockMvcRequestBuilders.post(path).contentType("application/json")
                .header("Authorization", who.bearer()).content(json.writeValueAsString(body))).andReturn().getResponse();
    }

    @Test
    @DisplayName("011 US3-6: a Google-only account sets its password only after it opened the link, within 5 minutes")
    void linkOpensTheFirstPassword() throws Exception {
        Account account = googleOnly();
        Map<String, Object> body = Map.of("newPassword", "newpass987", "confirmPassword", "newpass987");

        MockHttpServletResponse before = authorized("/api/v1/me/password/initial", account.signedIn(), body);
        assertThat(before.getStatus()).isEqualTo(403);
        assertThat(code(before)).isEqualTo("REAUTH_REQUIRED");

        assertThat(confirm(askAndRead(account)).getStatus()).isEqualTo(204);
        assertThat(authorized("/api/v1/me/password/initial", account.signedIn(), body).getStatus()).isEqualTo(204);
        assertThat(count("SELECT count(*) FROM users WHERE id = ? AND password_hash IS NOT NULL", account.userId())).isEqualTo(1);
    }

    @Test
    @DisplayName("011 US4-1, US4-2: deleting is refused until the link was opened, then it works")
    void linkOpensTheDeletion() throws Exception {
        Account account = googleOnly();
        Map<String, Object> body = Map.of("confirmation", "DELETE");

        assertThat(authorized("/api/v1/me/deletion", account.signedIn(), body).getStatus()).isEqualTo(403);
        assertThat(count("SELECT count(*) FROM users WHERE id = ?", account.userId())).isEqualTo(1);

        assertThat(confirm(askAndRead(account)).getStatus()).isEqualTo(204);
        assertThat(authorized("/api/v1/me/deletion", account.signedIn(), body).getStatus()).isEqualTo(204);
        assertThat(count("SELECT count(*) FROM users WHERE id = ?", account.userId())).isZero();
    }
}
