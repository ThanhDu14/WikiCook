package com.wikicook.admin.service;

import com.wikicook.admin.dto.CandidateRecipeDto;
import com.wikicook.admin.dto.FeaturedRecipeAdminItemDto;
import com.wikicook.admin.dto.PinFeaturedRecipeRequest;
import com.wikicook.admin.dto.ReorderFeaturedRecipesRequest;
import com.wikicook.admin.exception.AdminDomainException;
import com.wikicook.admin.exception.AdminErrorCode;
import com.wikicook.admin.repository.AdminFeaturedRecipeRepository;
import com.wikicook.admin.repository.AdminFeaturedRecipeRepository.RecipePinState;
import com.wikicook.auth.api.AuditWriter;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Administrator curation service for homepage featured recipes ({@code US5}, {@code UC-100-05}, {@code AD09-Featured}).
 */
@Service
public class FeaturedRecipeCurationService {

    private static final int MAX_FEATURED_SLOTS = 10;

    private final AdminFeaturedRecipeRepository repository;
    private final AuditWriter auditWriter;

    public FeaturedRecipeCurationService(
            AdminFeaturedRecipeRepository repository,
            AuditWriter auditWriter) {
        this.repository = repository;
        this.auditWriter = auditWriter;
    }

    @Transactional(readOnly = true)
    public List<FeaturedRecipeAdminItemDto> listFeatured() {
        return repository.findFeaturedRecipes();
    }

    @Transactional(readOnly = true)
    public List<CandidateRecipeDto> searchCandidates(String query, int limit) {
        int safeLimit = Math.min(Math.max(1, limit), 20);
        String cleanQuery = (query == null || query.isBlank()) ? null : query.trim();
        return repository.searchCandidates(cleanQuery, safeLimit);
    }

    @Transactional
    public List<FeaturedRecipeAdminItemDto> pinRecipe(long actorId, PinFeaturedRecipeRequest request) {
        if (request.recipeId() == null || request.position() == null) {
            throw AdminDomainException.validationError("Thiếu mã công thức hoặc vị trí nổi bật.");
        }
        int position = request.position();
        if (position < 1 || position > MAX_FEATURED_SLOTS) {
            throw AdminDomainException.validationError("Vị trí nổi bật phải nằm trong khoảng 1 đến 10.");
        }

        long recipeId = request.recipeId();
        RecipePinState state = repository.findRecipePinState(recipeId)
                .orElseThrow(() -> AdminDomainException.notFound("Không tìm thấy công thức với ID: " + recipeId));

        if (!"PUBLISHED".equals(state.status())) {
            throw AdminDomainException.featuredLimitExceeded(
                    "Chỉ có thể ghim công thức đang ở trạng thái PUBLISHED.");
        }

        if (state.featuredPosition() == null && repository.countFeatured() >= MAX_FEATURED_SLOTS) {
            throw AdminDomainException.featuredLimitExceeded(
                    "Danh sách công thức nổi bật đã đạt tối đa 10 món.");
        }

        Optional<Long> occupant = repository.findOccupantAtPosition(position);
        if (occupant.isPresent() && !occupant.get().equals(recipeId)) {
            throw new AdminDomainException(
                    AdminErrorCode.MODERATION_CONFLICT,
                    "Vị trí nổi bật #" + position + " đã có công thức khác chiếm giữ.");
        }

        try {
            repository.updateFeaturedPosition(recipeId, position);
        } catch (DataIntegrityViolationException e) {
            throw new AdminDomainException(
                    AdminErrorCode.MODERATION_CONFLICT,
                    "Vị trí nổi bật #" + position + " đã có công thức khác chiếm giữ.");
        }

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("operation", "PIN");
        details.put("position", position);
        details.put("previousPosition", state.featuredPosition());
        auditWriter.write("RECIPE_FEATURED", actorId, "RECIPE", recipeId, details);

        return repository.findFeaturedRecipes();
    }

    @Transactional
    public List<FeaturedRecipeAdminItemDto> reorderRecipes(long actorId, ReorderFeaturedRecipesRequest request) {
        List<Long> orderedIds = request.orderedRecipeIds();
        if (orderedIds == null || orderedIds.isEmpty() || orderedIds.size() > MAX_FEATURED_SLOTS) {
            throw AdminDomainException.validationError("Danh sách sắp xếp phải chứa từ 1 đến 10 công thức.");
        }
        Set<Long> uniqueIds = new LinkedHashSet<>();
        for (Long id : orderedIds) {
            if (id == null || !uniqueIds.add(id)) {
                throw AdminDomainException.validationError(
                        "Danh sách sắp xếp không được chứa ID rỗng hoặc trùng lặp.");
            }
        }

        Map<Long, RecipePinState> states = repository.findRecipePinStates(orderedIds);
        for (Long id : orderedIds) {
            RecipePinState state = states.get(id);
            if (state == null) {
                throw AdminDomainException.notFound("Không tìm thấy công thức với ID: " + id);
            }
            if (!"PUBLISHED".equals(state.status())) {
                throw AdminDomainException.featuredLimitExceeded(
                        "Chỉ có thể xếp nổi bật cho các công thức đang ở trạng thái PUBLISHED.");
            }
        }

        // Step 1: clear all existing featured_position values first (compatible with non-deferrable uq_recipes_featured)
        repository.clearAllFeaturedPositions();

        // Step 2: assign sequential positions 1..N without modifying recipes.version
        for (int i = 0; i < orderedIds.size(); i++) {
            repository.updateFeaturedPosition(orderedIds.get(i), i + 1);
        }

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("operation", "REORDER");
        details.put("orderedRecipeIds", List.copyOf(orderedIds));
        auditWriter.write("RECIPE_FEATURED", actorId, "RECIPE", null, details);

        return repository.findFeaturedRecipes();
    }

    @Transactional
    public void unpinRecipe(long recipeId, long actorId) {
        RecipePinState state = repository.findRecipePinState(recipeId)
                .orElseThrow(() -> AdminDomainException.notFound("Không tìm thấy công thức với ID: " + recipeId));
        if (state.featuredPosition() == null) {
            throw AdminDomainException.notFound("Công thức không nằm trong danh sách nổi bật.");
        }

        repository.updateFeaturedPosition(recipeId, null);

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("operation", "UNPIN");
        details.put("position", null);
        details.put("previousPosition", state.featuredPosition());
        auditWriter.write("RECIPE_FEATURED", actorId, "RECIPE", recipeId, details);
    }
}
