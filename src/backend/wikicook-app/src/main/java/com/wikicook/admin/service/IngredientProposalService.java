package com.wikicook.admin.service;

import com.wikicook.admin.dto.ApproveIngredientProposalRequest;
import com.wikicook.admin.dto.IngredientProposalItemDto;
import com.wikicook.admin.dto.IngredientProposalPageDto;
import com.wikicook.admin.dto.MergeIngredientProposalRequest;
import com.wikicook.admin.dto.RejectIngredientProposalRequest;
import com.wikicook.admin.dto.TaxonomyItemDto;
import com.wikicook.admin.exception.AdminDomainException;
import com.wikicook.admin.repository.AdminIngredientProposalRepository;
import com.wikicook.admin.repository.AdminIngredientProposalRepository.IngredientRecord;
import com.wikicook.admin.repository.DietaryNoticeWriteRepository;
import com.wikicook.auth.api.AuditWriter;
import com.wikicook.search.api.RecipeSearchIndexFacade;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service handling Moderator triage of user-proposed ingredients from the recipe editor
 * ({@code AD11-IngredientProposals}, {@code 060 FR-007}, {@code 011 FR-019}).
 */
@Service
public class IngredientProposalService {

    private static final String TARGET_INGREDIENT = "INGREDIENT";
    private static final Set<String> VALID_KINDS =
            Set.of("MEAT", "SEAFOOD", "EGG", "DAIRY", "HONEY", "PLANT", "OTHER");

    private final AdminIngredientProposalRepository repository;
    private final DietaryNoticeWriteRepository dietaryNoticeRepository;
    private final RecipeSearchIndexFacade searchIndexFacade;
    private final AuditWriter auditWriter;

    public IngredientProposalService(
            AdminIngredientProposalRepository repository,
            DietaryNoticeWriteRepository dietaryNoticeRepository,
            RecipeSearchIndexFacade searchIndexFacade,
            AuditWriter auditWriter) {
        this.repository = repository;
        this.dietaryNoticeRepository = dietaryNoticeRepository;
        this.searchIndexFacade = searchIndexFacade;
        this.auditWriter = auditWriter;
    }

    @Transactional(readOnly = true)
    public IngredientProposalPageDto listProposals(int page, int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 50);
        List<IngredientProposalItemDto> items = repository.findProposedQueue(safePage, safeSize);
        long total = repository.countProposedQueue();
        int totalPages = total == 0 ? 0 : (int) Math.ceil((double) total / safeSize);
        return new IngredientProposalPageDto(items, total, totalPages, safePage, safeSize);
    }

    @Transactional
    public TaxonomyItemDto approveProposal(
            long proposalId, long actorId, ApproveIngredientProposalRequest request) {
        if (request.kind() == null || !VALID_KINDS.contains(request.kind())) {
            throw AdminDomainException.validationError("Nhóm nguyên liệu không hợp lệ.");
        }
        IngredientRecord proposal = loadPendingProposal(proposalId);

        String canonicalName = (request.canonicalName() == null || request.canonicalName().isBlank())
                ? proposal.name().trim()
                : request.canonicalName().trim();
        if (canonicalName.isEmpty() || canonicalName.length() > 100) {
            throw AdminDomainException.validationError("Tên chuẩn nguyên liệu phải từ 1 đến 100 ký tự.");
        }

        if (repository.existsApprovedNormalizedName(canonicalName, proposalId)) {
            throw AdminDomainException.duplicateTaxonomyName(
                    "Nguyên liệu chuẩn \"" + canonicalName + "\" đã tồn tại trong danh mục.");
        }
        if (request.aisleCategoryId() != null && !repository.aisleCategoryExists(request.aisleCategoryId())) {
            throw AdminDomainException.validationError("Quầy siêu thị được chọn không tồn tại.");
        }
        List<Long> allergenIds = request.allergenIds() != null ? request.allergenIds() : List.of();
        if (!allergenIds.isEmpty() && !repository.allAllergensExist(allergenIds)) {
            throw AdminDomainException.validationError("Danh sách chất gây dị ứng có mã không hợp lệ.");
        }

        boolean updated;
        try {
            updated = repository.approveProposal(
                    proposalId, canonicalName, request.kind(), request.aisleCategoryId(), allergenIds);
        } catch (DataIntegrityViolationException e) {
            throw AdminDomainException.duplicateTaxonomyName(
                    "Nguyên liệu chuẩn \"" + canonicalName + "\" đã tồn tại trong danh mục.");
        }
        if (!updated) {
            throw AdminDomainException.moderationConflict();
        }

        for (Long recipeId : repository.findPublishedRecipeIdsUsingIngredient(proposalId)) {
            searchIndexFacade.reindex(recipeId);
        }

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("kind", request.kind());
        details.put("aisleCategoryId", request.aisleCategoryId());
        details.put("allergenIds", allergenIds);
        auditWriter.write("INGREDIENT_PROPOSAL_APPROVED", actorId, TARGET_INGREDIENT, proposalId, details);

        return repository.findIngredientTaxonomyItem(proposalId)
                .orElseThrow(() -> AdminDomainException.notFound("Không tìm thấy nguyên liệu vừa duyệt."));
    }

    @Transactional
    public TaxonomyItemDto mergeProposal(
            long proposalId, long actorId, MergeIngredientProposalRequest request) {
        if (request.targetIngredientId() == null || request.targetIngredientId().equals(proposalId)) {
            throw AdminDomainException.validationError("Nguyên liệu đích để gộp không hợp lệ.");
        }
        IngredientRecord proposal = loadPendingProposal(proposalId);
        IngredientRecord target = repository.findIngredientById(request.targetIngredientId())
                .orElseThrow(() -> AdminDomainException.notFound(
                        "Không tìm thấy nguyên liệu chuẩn đích với ID: " + request.targetIngredientId()));
        if (!"APPROVED".equals(target.status()) || !target.active()) {
            throw AdminDomainException.validationError(
                    "Chỉ được phép gộp vào một nguyên liệu chuẩn đang hoạt động (APPROVED).");
        }

        List<Long> affectedRecipes = repository.findAllRecipeIdsUsingIngredient(proposalId);
        List<Long> publishedRecipes = repository.findPublishedRecipeIdsUsingIngredient(proposalId);

        // Notify users excluding source ingredient BEFORE repointing/deleting user_excluded_ingredients rows
        dietaryNoticeRepository.notifyUsersOfMergedIngredient(proposalId, proposal.name(), target.name());

        if (!repository.mergeProposalIntoTarget(proposalId, target.id())) {
            throw AdminDomainException.moderationConflict();
        }

        for (Long recipeId : publishedRecipes) {
            searchIndexFacade.reindex(recipeId);
        }

        auditWriter.write(
                "INGREDIENT_PROPOSAL_MERGED",
                actorId,
                TARGET_INGREDIENT,
                target.id(),
                Map.of("mergedProposalId", proposalId, "affectedRecipes", affectedRecipes.size()));

        return repository.findIngredientTaxonomyItem(target.id())
                .orElseThrow(() -> AdminDomainException.notFound("Không tìm thấy nguyên liệu chuẩn sau khi gộp."));
    }

    @Transactional
    public void rejectProposal(
            long proposalId, long actorId, RejectIngredientProposalRequest request) {
        if (request.reason() == null || request.reason().trim().length() < 5) {
            throw AdminDomainException.validationError("Lý do từ chối nguyên liệu đề xuất phải có ít nhất 5 ký tự.");
        }
        IngredientRecord proposal = loadPendingProposal(proposalId);
        String cleanReason = request.reason().trim();
        String historyMessage = truncate(
                "Nguyên liệu đề xuất \"" + proposal.name() + "\" đã bị từ chối: " + cleanReason, 1000);

        List<Long> affectedPending = repository.rejectProposalAndReturnAffectedPendingRecipes(
                proposalId, actorId, historyMessage);
        if (affectedPending == null) {
            throw AdminDomainException.moderationConflict();
        }

        dietaryNoticeRepository.notifyUsersOfRemovedIngredient(proposalId, proposal.name());

        auditWriter.write(
                "INGREDIENT_PROPOSAL_REJECTED",
                actorId,
                TARGET_INGREDIENT,
                proposalId,
                Map.of("reason", cleanReason, "affectedPendingRecipes", affectedPending.size()));
    }

    private IngredientRecord loadPendingProposal(long proposalId) {
        IngredientRecord record = repository.findIngredientById(proposalId)
                .orElseThrow(() -> AdminDomainException.notFound(
                        "Không tìm thấy nguyên liệu đề xuất với ID: " + proposalId));
        if (!"PROPOSED".equals(record.status())) {
            throw AdminDomainException.moderationConflict();
        }
        return record;
    }

    private static String truncate(String value, int maxLength) {
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }
}
