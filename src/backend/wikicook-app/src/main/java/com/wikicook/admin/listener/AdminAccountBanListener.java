package com.wikicook.admin.listener;

import com.wikicook.admin.repository.AdminRecipeModerationRepository;
import com.wikicook.admin.repository.AdminRecipeModerationRepository.PendingRevisionRef;
import com.wikicook.auth.api.AccountBannedEvent;
import com.wikicook.auth.api.AuditWriter;
import com.wikicook.common.event.RecipeArchivedEvent;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Synchronous listener handling {@link AccountBannedEvent} inside {@code AccountAdminService.ban(...)}'s
 * transaction ({@code UC-100-03} AF 3.1, Edge Case 5).
 *
 * <p>Archives all {@code PUBLISHED} recipes of the banned user (clearing {@code featured_position} and firing
 * {@link RecipeArchivedEvent}) and rejects all {@code PENDING} recipes and {@code PENDING} revisions.
 */
@Component
public class AdminAccountBanListener {

    private static final String TARGET_RECIPE = "RECIPE";

    private final AdminRecipeModerationRepository recipeModerationRepository;
    private final AuditWriter auditWriter;
    private final ApplicationEventPublisher eventPublisher;

    public AdminAccountBanListener(
            AdminRecipeModerationRepository recipeModerationRepository,
            AuditWriter auditWriter,
            ApplicationEventPublisher eventPublisher) {
        this.recipeModerationRepository = recipeModerationRepository;
        this.auditWriter = auditWriter;
        this.eventPublisher = eventPublisher;
    }

    @EventListener
    public void onAccountBanned(AccountBannedEvent event) {
        String cleanReason = (event.reason() == null || event.reason().isBlank())
                ? "Tài khoản bị cấm vĩnh viễn"
                : event.reason().trim();
        String message = truncate("[Cấm vĩnh viễn tài khoản] " + cleanReason, 1000);

        List<Long> archivedIds = recipeModerationRepository.archiveAllPublishedRecipesByAuthor(event.userId());
        for (Long recipeId : archivedIds) {
            recipeModerationRepository.insertStatusHistory(
                    recipeId, null, "PUBLISHED", "ARCHIVED", event.actorId(), message);
            auditWriter.write(
                    "RECIPE_ARCHIVED",
                    event.actorId(),
                    TARGET_RECIPE,
                    recipeId,
                    Map.of("beforeStatus", "PUBLISHED", "afterStatus", "ARCHIVED", "reason", message));
            eventPublisher.publishEvent(new RecipeArchivedEvent(recipeId));
        }

        List<Long> rejectedIds = recipeModerationRepository.rejectAllPendingRecipesByAuthor(event.userId());
        for (Long recipeId : rejectedIds) {
            recipeModerationRepository.insertStatusHistory(
                    recipeId, null, "PENDING", "REJECTED", event.actorId(), message);
            Map<String, Object> details = new LinkedHashMap<>();
            details.put("beforeStatus", "PENDING");
            details.put("afterStatus", "REJECTED");
            details.put("reasonCategory", "OTHER");
            details.put("message", message);
            auditWriter.write("RECIPE_REJECTED", event.actorId(), TARGET_RECIPE, recipeId, details);
        }

        List<PendingRevisionRef> rejectedRevisions =
                recipeModerationRepository.rejectAllPendingRevisionsByAuthor(event.userId());
        for (PendingRevisionRef ref : rejectedRevisions) {
            recipeModerationRepository.insertStatusHistory(
                    ref.recipeId(), ref.revisionId(), "PENDING", "REJECTED", event.actorId(), message);
            Map<String, Object> details = new LinkedHashMap<>();
            details.put("beforeStatus", "PENDING");
            details.put("afterStatus", "REJECTED");
            details.put("reasonCategory", "OTHER");
            details.put("revisionId", ref.revisionId());
            details.put("message", message);
            auditWriter.write("RECIPE_REJECTED", event.actorId(), TARGET_RECIPE, ref.recipeId(), details);
        }
    }

    private static String truncate(String text, int maxLength) {
        return text.length() <= maxLength ? text : text.substring(0, maxLength);
    }
}
