package com.wikicook.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.wikicook.auth.api.AuditWriter;
import com.wikicook.auth.domain.TokenPurpose;
import com.wikicook.auth.domain.UserAccount;
import com.wikicook.auth.mail.LinkMailer;
import com.wikicook.auth.repository.UserAccountRepository;
import com.wikicook.auth.service.OneTimeTokenService.Issued;
import com.wikicook.common.security.AccountStatus;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** FR-022b, research R7: the decisions of the e-mail link re-authentication with the collaborators mocked. */
class ReauthEmailLinkServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-03T03:00:00Z");
    private static final String EMAIL = "an@mail.com";

    private final OneTimeTokenService tokens = mock(OneTimeTokenService.class);
    private final UserAccountRepository users = mock(UserAccountRepository.class);
    private final EmailRequestLimiter limiter = mock(EmailRequestLimiter.class);
    private final LinkMailer mailer = mock(LinkMailer.class);
    private final AuditWriter audit = mock(AuditWriter.class);
    private final JdbcTemplate jdbc = mock(JdbcTemplate.class);
    private final EmailHasher hasher = new EmailHasher("unit-test-hash-key-0123456789");
    private ReauthEmailLinkService service;

    @BeforeEach
    void setUp() {
        service = new ReauthEmailLinkService(tokens, users, limiter, hasher, mailer, audit, jdbc,
                Clock.fixed(NOW, ZoneOffset.UTC), new TransactionTemplate(mock(PlatformTransactionManager.class)));
    }

    private UserAccount account(String passwordHash, AccountStatus status) {
        UserAccount user = new UserAccount(EMAIL, passwordHash, "An", NOW);
        ReflectionTestUtils.setField(user, "id", 7L);
        user.setStatus(status);
        when(users.findById(7L)).thenReturn(Optional.of(user));
        return user;
    }

    @Test
    @DisplayName("an account with a password is told to use its password: no slot, no token, no mail")
    void passwordAccountIsRefused() {
        account("bcrypt-hash", AccountStatus.ACTIVE);

        assertThatThrownBy(() -> service.requestLink(7L, 11L)).isInstanceOfSatisfying(AuthException.class,
                e -> assertThat(e.code()).isEqualTo(AuthErrorCode.REAUTH_PASSWORD_REQUIRED));

        verifyNoInteractions(limiter, tokens, mailer);
    }

    @Test
    @DisplayName("the limit is taken before any token is made; a refusal makes no token and no mail")
    void limitComesFirst() {
        account(null, AccountStatus.ACTIVE);
        doThrow(AuthException.emailRateLimited(60)).when(limiter).requireSlot(anyString(), any());

        assertThatThrownBy(() -> service.requestLink(7L, 11L)).isInstanceOfSatisfying(AuthException.class,
                e -> assertThat(e.code()).isEqualTo(AuthErrorCode.EMAIL_RATE_LIMITED));

        verifyNoInteractions(tokens, mailer);
    }

    @Test
    @DisplayName("slot, then a 10 minute token tied to the session, then the mail to the account's own address")
    void requestOrder() {
        account(null, AccountStatus.ACTIVE);
        when(tokens.issue(7L, TokenPurpose.REAUTH_EMAIL, Duration.ofMinutes(10), 11L))
                .thenReturn(new Issued("raw-token", NOW.plusSeconds(600)));

        service.requestLink(7L, 11L);

        InOrder order = inOrder(limiter, tokens, mailer);
        order.verify(limiter).requireSlot(hasher.hash(EMAIL), TokenPurpose.REAUTH_EMAIL);
        order.verify(tokens).issue(7L, TokenPurpose.REAUTH_EMAIL, Duration.ofMinutes(10), 11L);
        order.verify(mailer).sendReauth(EMAIL, "An", "raw-token");
    }

    @Test
    @DisplayName("a token that cannot be used is TOKEN_INVALID and nothing is stamped or audited")
    void unusableTokenIsGeneric() {
        when(tokens.consumeBound(anyString(), any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.confirm("nope")).isInstanceOfSatisfying(AuthException.class,
                e -> assertThat(e.code()).isEqualTo(AuthErrorCode.TOKEN_INVALID));

        verifyNoInteractions(audit);
        verifyNoInteractions(jdbc);
    }

    @Test
    @DisplayName("a session that is gone or an account that is not active refuses, with the same TOKEN_INVALID, and writes no audit")
    void stampRefused() {
        when(tokens.consumeBound(anyString(), any())).thenReturn(Optional.of(new OneTimeTokenService.Bound(7L, 11L)));
        when(jdbc.update(anyString(), any(), anyLong(), anyLong(), any())).thenReturn(0);

        assertThatThrownBy(() -> service.confirm("t")).isInstanceOfSatisfying(AuthException.class,
                e -> assertThat(e.code()).isEqualTo(AuthErrorCode.TOKEN_INVALID));

        verify(audit, never()).write(anyString(), any(), anyString(), any(), any());
    }
}
