package com.wikicook.admin.listener;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.wikicook.admin.repository.AdminRecipeModerationRepository;
import com.wikicook.admin.repository.AdminRecipeModerationRepository.PendingRevisionRef;
import com.wikicook.auth.api.AccountBannedEvent;
import com.wikicook.auth.api.AuditWriter;
import com.wikicook.common.event.RecipeArchivedEvent;
import java.lang.reflect.Method;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;

@ExtendWith(MockitoExtension.class)
class AdminAccountBanListenerTest {

    @Mock
    private AdminRecipeModerationRepository repository;

    @Mock
    private AuditWriter auditWriter;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private AdminAccountBanListener listener;

    @BeforeEach
    void setUp() {
        listener = new AdminAccountBanListener(repository, auditWriter, eventPublisher);
    }

    @Test
    @DisplayName("onAccountBanned carries synchronous @EventListener annotation to join ban() transaction")
    void carriesSynchronousEventListenerAnnotation() throws Exception {
        Method method = AdminAccountBanListener.class.getMethod("onAccountBanned", AccountBannedEvent.class);
        assertThat(method.getAnnotation(EventListener.class)).isNotNull();
    }

    @Test
    @DisplayName("Cascades permanent ban: PUBLISHED -> ARCHIVED (with RecipeArchivedEvent), PENDING recipes & revisions -> REJECTED")
    void cascadesPermanentBanToPublishedAndPendingContent() {
        when(repository.archiveAllPublishedRecipesByAuthor(88L)).thenReturn(List.of(101L, 102L));
        when(repository.rejectAllPendingRecipesByAuthor(88L)).thenReturn(List.of(103L));
        when(repository.rejectAllPendingRevisionsByAuthor(88L))
                .thenReturn(List.of(new PendingRevisionRef(55L, 104L)));

        listener.onAccountBanned(new AccountBannedEvent(88L, 1L, "Spam hệ thống nghiêm trọng"));

        String expectedMsg = "[Cấm vĩnh viễn tài khoản] Spam hệ thống nghiêm trọng";

        verify(repository).insertStatusHistory(101L, null, "PUBLISHED", "ARCHIVED", 1L, expectedMsg);
        verify(repository).insertStatusHistory(102L, null, "PUBLISHED", "ARCHIVED", 1L, expectedMsg);
        verify(eventPublisher).publishEvent(new RecipeArchivedEvent(101L));
        verify(eventPublisher).publishEvent(new RecipeArchivedEvent(102L));
        verify(auditWriter).write(eq("RECIPE_ARCHIVED"), eq(1L), eq("RECIPE"), eq(101L), any());
        verify(auditWriter).write(eq("RECIPE_ARCHIVED"), eq(1L), eq("RECIPE"), eq(102L), any());

        verify(repository).insertStatusHistory(103L, null, "PENDING", "REJECTED", 1L, expectedMsg);
        verify(auditWriter).write(eq("RECIPE_REJECTED"), eq(1L), eq("RECIPE"), eq(103L), any());

        verify(repository).insertStatusHistory(104L, 55L, "PENDING", "REJECTED", 1L, expectedMsg);
        verify(auditWriter).write(eq("RECIPE_REJECTED"), eq(1L), eq("RECIPE"), eq(104L), any());
    }

    @Test
    @DisplayName("No-op audit/events when banned user has zero PUBLISHED or PENDING recipes")
    void handlesUserWithNoRecipesCleanly() {
        when(repository.archiveAllPublishedRecipesByAuthor(89L)).thenReturn(List.of());
        when(repository.rejectAllPendingRecipesByAuthor(89L)).thenReturn(List.of());
        when(repository.rejectAllPendingRevisionsByAuthor(89L)).thenReturn(List.of());

        listener.onAccountBanned(new AccountBannedEvent(89L, 1L, "   "));

        verifyNoInteractions(auditWriter, eventPublisher);
    }
}
