package com.wikicook.profile.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.wikicook.auth.api.PasswordService;
import com.wikicook.auth.api.ReauthService;
import com.wikicook.auth.api.SessionControl;
import com.wikicook.profile.dto.ChangePasswordRequest;
import com.wikicook.profile.dto.SetPasswordRequest;
import com.wikicook.profile.port.ProfileAuditPort;
import com.wikicook.profile.repository.UserCredentialRepository;
import com.wikicook.profile.repository.UserCredentialRepository.Credentials;
import java.time.Duration;
import java.util.Optional;
import java.util.function.Consumer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Spec 011 T073, US3-2, US3-3, research R10: the order of the steps of "change password" and "set password" against mocks
 * of spec 010 ({@code PasswordService}, {@code ReauthService}, {@code SessionControl}). What matters here: a wrong current
 * password stops before anything is hashed, the "same as current" check does not count a second wrong try, and BCrypt (the
 * check and the hash) finishes before the short transaction that writes starts.
 */
class PasswordChangeServiceTest {

    private static final long USER = 7;
    private static final long SESSION = 70;
    private static final String EMAIL = "member@example.com";
    private static final String OLD_HASH = "$2a$12$old";

    private final UserCredentialRepository credentials = mock(UserCredentialRepository.class);
    private final PasswordService passwords = mock(PasswordService.class);
    private final ReauthService reauth = mock(ReauthService.class);
    private final SessionControl sessions = mock(SessionControl.class);
    private final ProfileAuditPort audit = mock(ProfileAuditPort.class);
    private final TransactionTemplate transaction = mock(TransactionTemplate.class);
    private PasswordChangeService service;

    @BeforeEach
    void setUp() {
        doAnswer(invocation -> {
            invocation.<Consumer<TransactionStatus>>getArgument(0).accept(mock(TransactionStatus.class));
            return null;
        }).when(transaction).executeWithoutResult(any());
        service = new PasswordChangeService(credentials, passwords, reauth, sessions, audit, transaction);
    }

    private void accountWithPassword() {
        when(credentials.find(USER)).thenReturn(Optional.of(new Credentials(EMAIL, OLD_HASH)));
    }

    private static ChangePasswordRequest change(String current, String next, String confirm) {
        return new ChangePasswordRequest(current, next, confirm);
    }

    @Test
    @DisplayName("US3-2: a wrong current password is 422 INVALID_CURRENT_PASSWORD and nothing is hashed or written")
    void wrongCurrentPassword() {
        accountWithPassword();
        when(passwords.checkCurrent(USER, "wrong")).thenReturn(false);

        assertThatThrownBy(() -> service.change(USER, SESSION, change("wrong", "Banhmi2026x", "Banhmi2026x")))
                .isInstanceOfSatisfying(ProfileException.class,
                        e -> assertThat(e.code()).isEqualTo(ProfileErrorCode.INVALID_CURRENT_PASSWORD));

        verify(passwords, never()).hash(anyString());
        verify(credentials, never()).replaceHash(anyLong(), anyString(), anyString());
        verifyNoInteractions(sessions, audit);
    }

    @Test
    @DisplayName("US3-3: the same password after NFC is 422 PASSWORD_SAME_AS_CURRENT, and the current one was checked once")
    void sameAsCurrent() {
        accountWithPassword();
        when(passwords.checkCurrent(USER, "Bánh-mì-2026")).thenReturn(true);
        // the same text typed with decomposed characters
        String decomposed = java.text.Normalizer.normalize("Bánh-mì-2026", java.text.Normalizer.Form.NFD);

        assertThatThrownBy(() -> service.change(USER, SESSION, change("Bánh-mì-2026", decomposed, decomposed)))
                .isInstanceOfSatisfying(ProfileException.class,
                        e -> assertThat(e.code()).isEqualTo(ProfileErrorCode.PASSWORD_SAME_AS_CURRENT));

        verify(passwords, times(1)).checkCurrent(eq(USER), anyString());
        verify(passwords, never()).hash(anyString());
    }

    @Test
    @DisplayName("US3-3: the rules of spec 010 are applied to the new password with the account's email, then the confirmation")
    void rulesAndConfirmation() {
        accountWithPassword();
        when(passwords.checkCurrent(USER, "Current-pass-1")).thenReturn(true);
        when(passwords.hash(anyString())).thenReturn("$2a$12$new");
        when(credentials.replaceHash(anyLong(), anyString(), anyString())).thenReturn(true);

        service.change(USER, SESSION, change("Current-pass-1", "Banhmi2026x", "Banhmi2026x"));
        verify(passwords).validate("Banhmi2026x", EMAIL);

        assertThatThrownBy(() -> service.change(USER, SESSION, change("Current-pass-1", "Banhmi2026x", "Banhmi2026y")))
                .isInstanceOfSatisfying(ProfileException.class, e -> {
                    assertThat(e.code()).isEqualTo(ProfileErrorCode.VALIDATION_ERROR);
                    assertThat(e.errors()).extracting(ProfileException.FieldCode::field).containsExactly("confirmPassword");
                });
    }

    @Test
    @DisplayName("R10: BCrypt (check and hash) is done before the short transaction; inside it the hash is replaced against the old one, the other sessions end, the action is audited")
    void noTransactionAroundBcrypt() {
        accountWithPassword();
        when(passwords.checkCurrent(USER, "Current-pass-1")).thenReturn(true);
        when(passwords.hash("Banhmi2026x")).thenReturn("$2a$12$new");
        when(credentials.replaceHash(USER, OLD_HASH, "$2a$12$new")).thenReturn(true);

        service.change(USER, SESSION, change("Current-pass-1", "Banhmi2026x", "Banhmi2026x"));

        InOrder order = inOrder(passwords, transaction, credentials, sessions, audit);
        order.verify(passwords).checkCurrent(USER, "Current-pass-1");
        order.verify(passwords).hash("Banhmi2026x");
        order.verify(transaction).executeWithoutResult(any());
        order.verify(credentials).replaceHash(USER, OLD_HASH, "$2a$12$new");
        order.verify(sessions).revokeAllExcept(USER, SESSION);
        order.verify(audit).record(eq(USER), eq("PASSWORD_CHANGED"), any());
    }

    @Test
    @DisplayName("Edge: repeated clicks - when the hash is no longer the one that was checked, the change is refused and nothing else happens")
    void lostTheRace() {
        accountWithPassword();
        when(passwords.checkCurrent(USER, "Current-pass-1")).thenReturn(true);
        when(passwords.hash(anyString())).thenReturn("$2a$12$new");
        when(credentials.replaceHash(USER, OLD_HASH, "$2a$12$new")).thenReturn(false);

        assertThatThrownBy(() -> service.change(USER, SESSION, change("Current-pass-1", "Banhmi2026x", "Banhmi2026x")))
                .isInstanceOfSatisfying(ProfileException.class,
                        e -> assertThat(e.code()).isEqualTo(ProfileErrorCode.INVALID_CURRENT_PASSWORD));

        verifyNoInteractions(sessions, audit);
    }

    @Test
    @DisplayName("Edge: stale tab - an account without a password is 409 PASSWORD_NOT_SET before anything is checked")
    void noPassword() {
        when(credentials.find(USER)).thenReturn(Optional.of(new Credentials(EMAIL, null)));

        assertThatThrownBy(() -> service.change(USER, SESSION, change("x", "Banhmi2026x", "Banhmi2026x")))
                .isInstanceOfSatisfying(ProfileException.class,
                        e -> assertThat(e.code()).isEqualTo(ProfileErrorCode.PASSWORD_NOT_SET));

        verifyNoInteractions(passwords);
    }

    @Test
    @DisplayName("US3-5, US3-6: setting the first password needs a recent re-authentication, then hashes, writes against NULL, ends the other sessions")
    void setInitial() {
        when(credentials.find(USER)).thenReturn(Optional.of(new Credentials(EMAIL, null)));
        when(passwords.hash("Banhmi2026x")).thenReturn("$2a$12$new");
        when(credentials.setInitialHash(USER, "$2a$12$new")).thenReturn(true);

        service.setInitial(USER, SESSION, new SetPasswordRequest("Banhmi2026x", "Banhmi2026x"));

        InOrder order = inOrder(reauth, passwords, transaction, credentials, sessions, audit);
        order.verify(reauth).requireRecent(SESSION, Duration.ofMinutes(5));
        order.verify(passwords).validate("Banhmi2026x", EMAIL);
        order.verify(passwords).hash("Banhmi2026x");
        order.verify(transaction).executeWithoutResult(any());
        order.verify(credentials).setInitialHash(USER, "$2a$12$new");
        order.verify(sessions).revokeAllExcept(USER, SESSION);
        order.verify(audit).record(eq(USER), eq("PASSWORD_SET"), any());
        verify(passwords, never()).checkCurrent(anyLong(), anyString());
    }

    @Test
    @DisplayName("Edge: stale tab - an account that already has a password is 409 PASSWORD_ALREADY_SET, no re-authentication asked")
    void alreadySet() {
        accountWithPassword();

        assertThatThrownBy(() -> service.setInitial(USER, SESSION, new SetPasswordRequest("Banhmi2026x", "Banhmi2026x")))
                .isInstanceOfSatisfying(ProfileException.class,
                        e -> assertThat(e.code()).isEqualTo(ProfileErrorCode.PASSWORD_ALREADY_SET));

        verifyNoInteractions(reauth);
    }

    @Test
    @DisplayName("an unknown user is 404")
    void unknownUser() {
        when(credentials.find(USER)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.change(USER, SESSION, change("x", "Banhmi2026x", "Banhmi2026x")))
                .isInstanceOfSatisfying(ProfileException.class,
                        e -> assertThat(e.code()).isEqualTo(ProfileErrorCode.USER_NOT_FOUND));
    }

    @Test
    @DisplayName("NFR-004: the request records never print a password")
    void requestsDoNotPrintPasswords() {
        assertThat(change("Secret-current-1", "Secret-new-2", "Secret-new-2").toString()).doesNotContain("Secret");
        assertThat(new SetPasswordRequest("Secret-new-2", "Secret-new-2").toString()).doesNotContain("Secret");
    }
}
