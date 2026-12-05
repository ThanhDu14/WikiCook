package com.wikicook.profile.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.wikicook.auth.api.AccountGuard;
import com.wikicook.auth.api.BlockedEmails;
import com.wikicook.auth.api.ClosureTokens;
import com.wikicook.auth.api.ReauthService;
import com.wikicook.auth.service.AuthErrorCode;
import com.wikicook.auth.service.AuthException;
import com.wikicook.common.media.MediaStorage;
import com.wikicook.profile.port.AuthoredRecipeCleanupPort;
import com.wikicook.profile.port.CooksnapCleanupPort;
import com.wikicook.profile.port.ProfileAuditPort;
import com.wikicook.profile.repository.AccountRowRepository;
import com.wikicook.profile.repository.AccountRowRepository.AccountRow;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

/**
 * Spec 011 T085, research R11: the order of the steps of account deletion against mocks. {@code InOrder} is the point:
 * the confirmation word before anything costs anything, then the re-authentication (or the closure token), the guard of
 * spec 010, the lock on the row, the block list only for a banned account, the audit, the two ports, and the
 * {@code DELETE} last. The transaction itself (all or nothing) is proved by {@code AccountDeletionFailureIT}.
 */
class AccountDeletionServiceTest {

    private static final long USER = 7;
    private static final long SESSION = 70;
    private static final String EMAIL = "member@example.com";

    private final ReauthService reauth = mock(ReauthService.class);
    private final ClosureTokens closure = mock(ClosureTokens.class);
    private final AccountGuard guard = mock(AccountGuard.class);
    private final AccountRowRepository rows = mock(AccountRowRepository.class);
    private final BlockedEmails blocked = mock(BlockedEmails.class);
    private final ProfileAuditPort audit = mock(ProfileAuditPort.class);
    private final AuthoredRecipeCleanupPort recipes = mock(AuthoredRecipeCleanupPort.class);
    private final CooksnapCleanupPort cooksnaps = mock(CooksnapCleanupPort.class);
    private final MediaStorage storage = mock(MediaStorage.class);
    private AccountDeletionService service;

    @BeforeEach
    void setUp() {
        service = new AccountDeletionService(reauth, closure, guard, rows, blocked, audit, recipes, cooksnaps, storage);
    }

    private void row(String status, String avatar) {
        when(rows.lockById(USER)).thenReturn(Optional.of(new AccountRow(EMAIL, status, avatar)));
    }

    @Test
    @DisplayName("R11: an active account - confirmation, re-authentication, guard, lock, audit, two ports, DELETE; no block list")
    void activeAccountOrder() {
        row("ACTIVE", "av.webp");

        service.deleteMine(USER, SESSION, "DELETE");

        InOrder order = inOrder(reauth, guard, rows, audit, recipes, cooksnaps);
        order.verify(reauth).requireRecent(SESSION, Duration.ofMinutes(5));
        order.verify(guard).assertSelfDeletionAllowed(USER);
        order.verify(rows).lockById(USER);
        order.verify(audit).record(eq(USER), eq("ACCOUNT_DELETED"), eq(Map.of("banned", false)));
        order.verify(recipes).deleteUnpublished(USER);
        order.verify(cooksnaps).deleteAll(USER);
        order.verify(rows).delete(USER);
        verifyNoInteractions(blocked, closure);
        verify(storage).delete("av.webp"); // no transaction in a unit test: the "after commit" part runs at once
    }

    @Test
    @DisplayName("US4-2: any other text than DELETE (also delete in lower case) is 422 CONFIRMATION_MISMATCH before anything else")
    void confirmationFirst() {
        for (String text : new String[] {"delete", "Delete", " DELETE", "DELETE ", "", null}) {
            assertThatThrownBy(() -> service.deleteMine(USER, SESSION, text)).isInstanceOfSatisfying(ProfileException.class,
                    e -> assertThat(e.code()).isEqualTo(ProfileErrorCode.CONFIRMATION_MISMATCH));
        }
        verifyNoInteractions(reauth, guard, rows, audit, recipes, cooksnaps, blocked, closure);
    }

    @Test
    @DisplayName("US4-2: without a recent re-authentication nothing else is touched")
    void reauthenticationFirst() {
        org.mockito.Mockito.doThrow(AuthException.reauthRequired()).when(reauth).requireRecent(SESSION, Duration.ofMinutes(5));

        assertThatThrownBy(() -> service.deleteMine(USER, SESSION, "DELETE")).isInstanceOfSatisfying(AuthException.class,
                e -> assertThat(e.code()).isEqualTo(AuthErrorCode.REAUTH_REQUIRED));

        verifyNoInteractions(guard, rows, audit, recipes, cooksnaps);
    }

    @Test
    @DisplayName("US4-8, US4-10: the guard of spec 010 refuses (last Administrator, suspended) before the row is locked")
    void guardRefuses() {
        org.mockito.Mockito.doThrow(AuthException.lastAdministrator()).when(guard).assertSelfDeletionAllowed(USER);

        assertThatThrownBy(() -> service.deleteMine(USER, SESSION, "DELETE")).isInstanceOf(AuthException.class);

        verifyNoInteractions(rows, audit, recipes, cooksnaps, blocked);
    }

    @Test
    @DisplayName("R11 step 3: a state that is not the one of the door is 409 ACCOUNT_STATE_CHANGED; a suspension is 403; a missing row 404")
    void stateIsReadAgainUnderTheLock() {
        row("BANNED", null);
        assertThatThrownBy(() -> service.deleteMine(USER, SESSION, "DELETE")).isInstanceOfSatisfying(ProfileException.class,
                e -> assertThat(e.code()).isEqualTo(ProfileErrorCode.ACCOUNT_STATE_CHANGED));

        row("SUSPENDED", null);
        assertThatThrownBy(() -> service.deleteMine(USER, SESSION, "DELETE")).isInstanceOfSatisfying(AuthException.class,
                e -> assertThat(e.code()).isEqualTo(AuthErrorCode.ACCOUNT_SUSPENDED));

        when(rows.lockById(USER)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.deleteMine(USER, SESSION, "DELETE")).isInstanceOfSatisfying(ProfileException.class,
                e -> assertThat(e.code()).isEqualTo(ProfileErrorCode.USER_NOT_FOUND));

        verify(rows, never()).delete(anyLong());
        verifyNoInteractions(recipes, cooksnaps);
    }

    @Test
    @DisplayName("FR-037b: a banned account through the closure token - consume, guard, lock, block the email, audit, ports, DELETE")
    void bannedAccountOrder() {
        when(closure.consume("token-1")).thenReturn(OptionalLong.of(USER));
        row("BANNED", null);

        service.closeBanned("token-1", "DELETE");

        InOrder order = inOrder(closure, guard, rows, blocked, audit, recipes, cooksnaps);
        order.verify(closure).consume("token-1");
        order.verify(guard).assertSelfDeletionAllowed(USER);
        order.verify(rows).lockById(USER);
        order.verify(blocked).block(EMAIL);
        order.verify(audit).record(eq(USER), eq("ACCOUNT_DELETED"), eq(Map.of("banned", true)));
        order.verify(recipes).deleteUnpublished(USER);
        order.verify(cooksnaps).deleteAll(USER);
        order.verify(rows).delete(USER);
        verifyNoInteractions(reauth);
    }

    @Test
    @DisplayName("FR-037b: a closure token that is not valid is 410 TOKEN_INVALID; one for an account that is no longer banned is 409")
    void closureToken() {
        when(closure.consume("bad")).thenReturn(OptionalLong.empty());
        assertThatThrownBy(() -> service.closeBanned("bad", "DELETE")).isInstanceOfSatisfying(ProfileException.class,
                e -> assertThat(e.code()).isEqualTo(ProfileErrorCode.TOKEN_INVALID));
        verifyNoInteractions(guard, rows, blocked);

        when(closure.consume("lifted")).thenReturn(OptionalLong.of(USER));
        row("ACTIVE", null);
        assertThatThrownBy(() -> service.closeBanned("lifted", "DELETE")).isInstanceOfSatisfying(ProfileException.class,
                e -> assertThat(e.code()).isEqualTo(ProfileErrorCode.ACCOUNT_STATE_CHANGED));
        verify(blocked, never()).block(anyString());
    }

    @Test
    @DisplayName("US4-2: a wrong confirmation does not spend the closure token")
    void wrongWordKeepsTheToken() {
        assertThatThrownBy(() -> service.closeBanned("token-1", "delete")).isInstanceOf(ProfileException.class);

        verifyNoInteractions(closure);
    }
}
