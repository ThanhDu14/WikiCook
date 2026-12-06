package com.wikicook.admin.service;

import com.wikicook.admin.domain.TaxonomyKind;
import com.wikicook.admin.dto.AllergenChipDto;
import com.wikicook.admin.dto.TaxonomyItemDto;
import com.wikicook.admin.dto.TaxonomyLookupsDto;
import com.wikicook.admin.dto.TaxonomyPageDto;
import com.wikicook.admin.dto.TaxonomyStatusRequest;
import com.wikicook.admin.dto.UpsertCategoryOrCuisineRequest;
import com.wikicook.admin.dto.UpsertIngredientRequest;
import com.wikicook.admin.dto.UpsertTagRequest;
import com.wikicook.admin.exception.AdminDomainException;
import com.wikicook.admin.repository.AdminTaxonomyRepository;
import com.wikicook.admin.repository.AdminTaxonomyRepository.ReferenceSummary;
import com.wikicook.admin.repository.DietaryNoticeWriteRepository;
import com.wikicook.auth.api.AuditWriter;
import com.wikicook.search.api.RecipeSearchIndexFacade;
import java.text.Normalizer;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Administrator master taxonomy management service across Categories, Cuisines, Tags, and Master Ingredients
 * ({@code US4}, {@code UC-100-04}, {@code AD08-Taxonomy}).
 */
@Service
public class AdminTaxonomyService {

    private static final String DUPLICATE_MESSAGE = "Tên đã tồn tại. Vui lòng chọn tên khác.";
    private static final Pattern COMBINING_MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern NON_ALPHANUMERIC = Pattern.compile("[^a-z0-9]+");
    private static final Set<String> VALID_TAG_KINDS = Set.of("TAG", "EQUIPMENT", "METHOD");
    private static final Set<String> VALID_INGREDIENT_KINDS =
            Set.of("MEAT", "SEAFOOD", "EGG", "DAIRY", "HONEY", "PLANT", "OTHER");

    private final AdminTaxonomyRepository repository;
    private final DietaryNoticeWriteRepository dietaryNoticeRepository;
    private final RecipeSearchIndexFacade searchIndexFacade;
    private final AuditWriter auditWriter;

    public AdminTaxonomyService(
            AdminTaxonomyRepository repository,
            DietaryNoticeWriteRepository dietaryNoticeRepository,
            RecipeSearchIndexFacade searchIndexFacade,
            AuditWriter auditWriter) {
        this.repository = repository;
        this.dietaryNoticeRepository = dietaryNoticeRepository;
        this.searchIndexFacade = searchIndexFacade;
        this.auditWriter = auditWriter;
    }

    @Transactional(readOnly = true)
    public TaxonomyLookupsDto getLookups() {
        return repository.loadLookups();
    }

    @Transactional(readOnly = true)
    public TaxonomyPageDto listItems(
            String taxonomyType, String query, Boolean active, String subKind, int page, int size) {
        TaxonomyKind kind = parseTaxonomyKind(taxonomyType);
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 50);
        String cleanQuery = (query == null || query.isBlank()) ? null : query.trim();

        List<TaxonomyItemDto> items = repository.findItems(kind, cleanQuery, active, subKind, safePage, safeSize);
        long total = repository.countItems(kind, cleanQuery, active, subKind);
        int totalPages = total == 0 ? 0 : (int) Math.ceil((double) total / safeSize);
        return new TaxonomyPageDto(items, total, totalPages, safePage, safeSize);
    }

    @Transactional
    public TaxonomyItemDto createCategory(long actorId, UpsertCategoryOrCuisineRequest request) {
        return upsertCategoryOrCuisine(TaxonomyKind.CATEGORY, null, actorId, request);
    }

    @Transactional
    public TaxonomyItemDto updateCategory(long id, long actorId, UpsertCategoryOrCuisineRequest request) {
        return upsertCategoryOrCuisine(TaxonomyKind.CATEGORY, id, actorId, request);
    }

    @Transactional
    public TaxonomyItemDto createCuisine(long actorId, UpsertCategoryOrCuisineRequest request) {
        return upsertCategoryOrCuisine(TaxonomyKind.CUISINE, null, actorId, request);
    }

    @Transactional
    public TaxonomyItemDto updateCuisine(long id, long actorId, UpsertCategoryOrCuisineRequest request) {
        return upsertCategoryOrCuisine(TaxonomyKind.CUISINE, id, actorId, request);
    }

    @Transactional
    public TaxonomyItemDto createTag(long actorId, UpsertTagRequest request) {
        return upsertTag(null, actorId, request);
    }

    @Transactional
    public TaxonomyItemDto updateTag(long id, long actorId, UpsertTagRequest request) {
        return upsertTag(id, actorId, request);
    }

    @Transactional
    public TaxonomyItemDto createIngredient(long actorId, UpsertIngredientRequest request) {
        return upsertIngredient(null, actorId, request);
    }

    @Transactional
    public TaxonomyItemDto updateIngredient(long id, long actorId, UpsertIngredientRequest request) {
        return upsertIngredient(id, actorId, request);
    }

    @Transactional
    public TaxonomyItemDto changeStatus(
            String taxonomyType, long id, long actorId, TaxonomyStatusRequest request) {
        TaxonomyKind kind = parseTaxonomyKind(taxonomyType);
        TaxonomyItemDto existing = repository.findItemById(kind, id)
                .orElseThrow(() -> AdminDomainException.notFound("Không tìm thấy mục danh mục với ID: " + id));

        boolean nextActive = Boolean.TRUE.equals(request.active());
        repository.updateStatus(kind, id, nextActive);

        if (kind == TaxonomyKind.INGREDIENT && existing.active() && !nextActive) {
            dietaryNoticeRepository.notifyUsersOfRemovedIngredient(id, existing.name());
        }

        String auditAction = nextActive ? "TAXONOMY_UPDATED" : "TAXONOMY_DEACTIVATED";
        auditWriter.write(auditAction, actorId, kind.name(), id, Map.of("isActive", nextActive));

        return repository.findItemById(kind, id)
                .orElseThrow(() -> AdminDomainException.notFound("Không tìm thấy mục danh mục sau khi cập nhật."));
    }

    @Transactional
    public void deleteUnusedItem(String taxonomyType, long id, long actorId) {
        TaxonomyKind kind = parseTaxonomyKind(taxonomyType);
        repository.findItemById(kind, id)
                .orElseThrow(() -> AdminDomainException.notFound("Không tìm thấy mục danh mục với ID: " + id));

        ReferenceSummary refs = repository.countReferences(kind, id);
        if (refs.totalReferenceCount() > 0) {
            long displayCount = Math.max(1L, refs.recipeReferenceCount());
            throw AdminDomainException.taxonomyInUse(displayCount);
        }

        try {
            repository.hardDelete(kind, id);
        } catch (DataIntegrityViolationException e) {
            throw AdminDomainException.taxonomyInUse(1L);
        }

        auditWriter.write(
                "TAXONOMY_DEACTIVATED",
                actorId,
                kind.name(),
                id,
                Map.of("isActive", false, "hardDeleted", true));
    }

    private TaxonomyItemDto upsertCategoryOrCuisine(
            TaxonomyKind kind, Long id, long actorId, UpsertCategoryOrCuisineRequest request) {
        String cleanName = validateName(request.name(), 60);
        String slug = slugify(cleanName);
        int position = request.position() != null ? request.position() : 0;
        boolean active = request.active() == null || request.active();

        if (id != null) {
            repository.findItemById(kind, id)
                    .orElseThrow(() -> AdminDomainException.notFound("Không tìm thấy mục danh mục với ID: " + id));
        }

        long excludeId = id != null ? id : -1L;
        if (repository.existsCategoryOrCuisineDuplicate(kind, cleanName, slug, excludeId)) {
            throw AdminDomainException.duplicateTaxonomyName(DUPLICATE_MESSAGE);
        }

        long targetId;
        try {
            if (id == null) {
                targetId = repository.insertCategoryOrCuisine(kind, cleanName, slug, position, active);
                Map<String, Object> details = new LinkedHashMap<>();
                details.put("slug", slug);
                details.put("kind", kind.name());
                auditWriter.write("TAXONOMY_CREATED", actorId, kind.name(), targetId, details);
            } else {
                targetId = id;
                repository.updateCategoryOrCuisine(kind, id, cleanName, slug, position, active);
                String action = active ? "TAXONOMY_UPDATED" : "TAXONOMY_DEACTIVATED";
                auditWriter.write(action, actorId, kind.name(), id, Map.of("isActive", active));
            }
        } catch (DataIntegrityViolationException e) {
            throw AdminDomainException.duplicateTaxonomyName(DUPLICATE_MESSAGE);
        }

        return repository.findItemById(kind, targetId)
                .orElseThrow(() -> AdminDomainException.notFound("Không tìm thấy mục danh mục vừa lưu."));
    }

    private TaxonomyItemDto upsertTag(Long id, long actorId, UpsertTagRequest request) {
        String cleanName = validateName(request.name(), 60);
        if (request.kind() == null || !VALID_TAG_KINDS.contains(request.kind())) {
            throw AdminDomainException.validationError("Phân loại thẻ không hợp lệ (TAG, EQUIPMENT, METHOD).");
        }
        String slug = slugify(cleanName);
        int position = request.position() != null ? request.position() : 0;
        boolean active = request.active() == null || request.active();

        TaxonomyItemDto existing = null;
        if (id != null) {
            existing = repository.findItemById(TaxonomyKind.TAG, id)
                    .orElseThrow(() -> AdminDomainException.notFound("Không tìm thấy thẻ với ID: " + id));
        }

        long excludeId = id != null ? id : -1L;
        if (repository.existsTagDuplicate(request.kind(), cleanName, slug, excludeId)) {
            throw AdminDomainException.duplicateTaxonomyName(DUPLICATE_MESSAGE);
        }

        long targetId;
        try {
            if (id == null) {
                targetId = repository.insertTag(cleanName, slug, request.kind(), position, active);
                Map<String, Object> details = new LinkedHashMap<>();
                details.put("slug", slug);
                details.put("kind", request.kind());
                auditWriter.write("TAXONOMY_CREATED", actorId, TaxonomyKind.TAG.name(), targetId, details);
            } else {
                targetId = id;
                repository.updateTag(id, cleanName, slug, request.kind(), position, active);
                if (!Objects.equals(existing.name(), cleanName) || !Objects.equals(existing.subKind(), request.kind())) {
                    for (Long recipeId : repository.findPublishedRecipeIdsForTag(id)) {
                        searchIndexFacade.reindex(recipeId);
                    }
                }
                String action = active ? "TAXONOMY_UPDATED" : "TAXONOMY_DEACTIVATED";
                auditWriter.write(action, actorId, TaxonomyKind.TAG.name(), id, Map.of("isActive", active));
            }
        } catch (DataIntegrityViolationException e) {
            throw AdminDomainException.duplicateTaxonomyName(DUPLICATE_MESSAGE);
        }

        return repository.findItemById(TaxonomyKind.TAG, targetId)
                .orElseThrow(() -> AdminDomainException.notFound("Không tìm thấy thẻ vừa lưu."));
    }

    private TaxonomyItemDto upsertIngredient(Long id, long actorId, UpsertIngredientRequest request) {
        String cleanName = validateName(request.name(), 100);
        if (request.kind() == null || !VALID_INGREDIENT_KINDS.contains(request.kind())) {
            throw AdminDomainException.validationError("Nhóm nguyên liệu không hợp lệ.");
        }
        boolean active = request.active() == null || request.active();

        TaxonomyItemDto existing = null;
        if (id != null) {
            existing = repository.findItemById(TaxonomyKind.INGREDIENT, id)
                    .orElseThrow(() -> AdminDomainException.notFound("Không tìm thấy nguyên liệu với ID: " + id));
        }

        long excludeId = id != null ? id : -1L;
        if (repository.existsApprovedIngredientDuplicate(cleanName, excludeId)) {
            throw AdminDomainException.duplicateTaxonomyName(DUPLICATE_MESSAGE);
        }
        if (request.aisleCategoryId() != null && !repository.aisleCategoryExists(request.aisleCategoryId())) {
            throw AdminDomainException.validationError("Quầy siêu thị được chọn không tồn tại.");
        }

        Set<Long> allergenIds = new LinkedHashSet<>();
        if (request.allergenIds() != null) {
            for (Long alId : request.allergenIds()) {
                if (alId != null) {
                    allergenIds.add(alId);
                }
            }
        }
        if (!allergenIds.isEmpty() && !repository.allAllergensExist(allergenIds)) {
            throw AdminDomainException.validationError("Danh sách chất gây dị ứng có mã không hợp lệ.");
        }

        long targetId;
        try {
            if (id == null) {
                targetId = repository.insertIngredient(
                        cleanName, request.kind(), request.aisleCategoryId(), allergenIds, active);
                Map<String, Object> details = new LinkedHashMap<>();
                details.put("slug", null);
                details.put("kind", request.kind());
                auditWriter.write("TAXONOMY_CREATED", actorId, TaxonomyKind.INGREDIENT.name(), targetId, details);
            } else {
                targetId = id;
                Set<Long> previousAllergens = existing.allergens().stream()
                        .map(AllergenChipDto::id)
                        .collect(Collectors.toSet());

                repository.updateIngredient(
                        id, cleanName, request.kind(), request.aisleCategoryId(), allergenIds, active);

                if (existing.active()) {
                    for (Long oldAllergenId : previousAllergens) {
                        if (!allergenIds.contains(oldAllergenId)) {
                            dietaryNoticeRepository.notifyUsersOfRemovedAllergenFromIngredient(
                                    oldAllergenId, cleanName);
                        }
                    }
                    if (!active) {
                        dietaryNoticeRepository.notifyUsersOfRemovedIngredient(id, cleanName);
                    }
                }

                if (!Objects.equals(existing.name(), cleanName)) {
                    for (Long recipeId : repository.findPublishedRecipeIdsForIngredient(id)) {
                        searchIndexFacade.reindex(recipeId);
                    }
                }

                String action = active ? "TAXONOMY_UPDATED" : "TAXONOMY_DEACTIVATED";
                auditWriter.write(action, actorId, TaxonomyKind.INGREDIENT.name(), id, Map.of("isActive", active));
            }
        } catch (DataIntegrityViolationException e) {
            throw AdminDomainException.duplicateTaxonomyName(DUPLICATE_MESSAGE);
        }

        return repository.findItemById(TaxonomyKind.INGREDIENT, targetId)
                .orElseThrow(() -> AdminDomainException.notFound("Không tìm thấy nguyên liệu vừa lưu."));
    }

    public static TaxonomyKind parseTaxonomyKind(String taxonomyType) {
        if (taxonomyType == null) {
            throw AdminDomainException.validationError("Loại danh mục không hợp lệ.");
        }
        return switch (taxonomyType.trim().toLowerCase(Locale.ROOT)) {
            case "categories" -> TaxonomyKind.CATEGORY;
            case "cuisines" -> TaxonomyKind.CUISINE;
            case "tags" -> TaxonomyKind.TAG;
            case "ingredients" -> TaxonomyKind.INGREDIENT;
            default -> throw AdminDomainException.validationError("Loại danh mục không hợp lệ: " + taxonomyType);
        };
    }

    public static String slugify(String rawName) {
        String decomposed = Normalizer.normalize(rawName.trim(), Normalizer.Form.NFD);
        String withoutMarks = COMBINING_MARKS.matcher(decomposed).replaceAll("")
                .replace('đ', 'd')
                .replace('Đ', 'd')
                .toLowerCase(Locale.ROOT);
        String slug = NON_ALPHANUMERIC.matcher(withoutMarks).replaceAll("-")
                .replaceAll("^-+|-+$", "");
        if (slug.isEmpty()) {
            slug = "item";
        }
        return slug.length() <= 60 ? slug : slug.substring(0, 60).replaceAll("-+$", "");
    }

    private static String validateName(String name, int maxLen) {
        if (name == null || name.isBlank()) {
            throw AdminDomainException.validationError("Tên danh mục không được để trống.");
        }
        String trimmed = name.trim();
        if (trimmed.length() > maxLen) {
            throw AdminDomainException.validationError("Tên danh mục vượt quá độ dài tối đa " + maxLen + " ký tự.");
        }
        return trimmed;
    }
}
