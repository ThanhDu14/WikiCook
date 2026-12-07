package com.wikicook.admin.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.wikicook.admin.domain.TaxonomyKind;
import com.wikicook.admin.dto.AllergenChipDto;
import com.wikicook.admin.dto.TaxonomyItemDto;
import com.wikicook.admin.dto.TaxonomyLookupsDto;
import com.wikicook.admin.dto.TaxonomyLookupsDto.AisleCategoryOptionDto;
import com.wikicook.admin.dto.TaxonomyPageDto;
import com.wikicook.admin.dto.TaxonomyStatusRequest;
import com.wikicook.admin.dto.UpsertCategoryOrCuisineRequest;
import com.wikicook.admin.dto.UpsertIngredientRequest;
import com.wikicook.admin.dto.UpsertTagRequest;
import com.wikicook.admin.exception.AdminDomainException;
import com.wikicook.admin.exception.AdminErrorCode;
import com.wikicook.admin.repository.AdminTaxonomyRepository;
import com.wikicook.admin.repository.AdminTaxonomyRepository.ReferenceSummary;
import com.wikicook.admin.repository.DietaryNoticeWriteRepository;
import com.wikicook.auth.api.AuditWriter;
import com.wikicook.search.api.RecipeSearchIndexFacade;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AdminTaxonomyServiceTest {

    @Mock
    private AdminTaxonomyRepository repository;

    @Mock
    private DietaryNoticeWriteRepository dietaryNoticeRepository;

    @Mock
    private RecipeSearchIndexFacade searchIndexFacade;

    @Mock
    private AuditWriter auditWriter;

    private AdminTaxonomyService service;

    @BeforeEach
    void setUp() {
        service = new AdminTaxonomyService(
                repository, dietaryNoticeRepository, searchIndexFacade, auditWriter);
    }

    private static TaxonomyItemDto itemDto(
            long id, TaxonomyKind kind, String name, String slug, String subKind, boolean active, List<AllergenChipDto> allergens) {
        return new TaxonomyItemDto(
                id, kind, name, slug, subKind, null, null, allergens, 2L, 3L, active, 0, Instant.now());
    }

    @Test
    @DisplayName("slugify folds Vietnamese diacritics including đ/Đ and normalizes separators")
    void slugifyFoldsVietnameseDiacritics() {
        assertThat(AdminTaxonomyService.slugify("Đồ Nướng & Hải Sản Đặc Biệt!"))
                .isEqualTo("do-nuong-hai-san-dac-biet");
        assertThat(AdminTaxonomyService.slugify("  Món Chay Thanh Đạm  "))
                .isEqualTo("mon-chay-thanh-dam");
    }

    @Test
    @DisplayName("getLookups and listItems parse taxonomy types and reject unknown type with 400")
    void lookupsAndListItemsValidateTaxonomyType() {
        TaxonomyLookupsDto lookups = new TaxonomyLookupsDto(
                List.of(new AllergenChipDto(1L, "MILK", "Sữa")),
                List.of(new AisleCategoryOptionDto(2L, "PRODUCE", "Rau củ")));
        when(repository.loadLookups()).thenReturn(lookups);
        assertThat(service.getLookups()).isEqualTo(lookups);

        TaxonomyItemDto cat = itemDto(1L, TaxonomyKind.CATEGORY, "Món nước", "mon-nuoc", null, true, List.of());
        when(repository.findItems(TaxonomyKind.CATEGORY, "nước", true, null, 0, 20)).thenReturn(List.of(cat));
        when(repository.countItems(TaxonomyKind.CATEGORY, "nước", true, null)).thenReturn(1L);

        TaxonomyPageDto page = service.listItems("categories", "  nước ", true, null, 0, 20);
        assertThat(page.items()).containsExactly(cat);
        assertThat(page.totalElements()).isEqualTo(1L);

        assertThatThrownBy(() -> service.listItems("unknown", null, null, null, 0, 20))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.VALIDATION_ERROR);
    }

    @Test
    @DisplayName("createCategory, createCuisine, and updateTag generate slugs, block duplicates (409), and reindex renamed tags")
    void createCategoryCuisineAndUpdateTag() {
        when(repository.existsCategoryOrCuisineDuplicate(TaxonomyKind.CATEGORY, "Món tráng miệng", "mon-trang-mieng", -1L))
                .thenReturn(false);
        when(repository.insertCategoryOrCuisine(TaxonomyKind.CATEGORY, "Món tráng miệng", "mon-trang-mieng", 3, true))
                .thenReturn(15L);
        TaxonomyItemDto createdCat = itemDto(
                15L, TaxonomyKind.CATEGORY, "Món tráng miệng", "mon-trang-mieng", null, true, List.of());
        when(repository.findItemById(TaxonomyKind.CATEGORY, 15L)).thenReturn(Optional.of(createdCat));

        TaxonomyItemDto res = service.createCategory(1L, new UpsertCategoryOrCuisineRequest("Món tráng miệng", 3, true));
        assertThat(res.slug()).isEqualTo("mon-trang-mieng");
        verify(auditWriter).write(eq("TAXONOMY_CREATED"), eq(1L), eq("CATEGORY"), eq(15L), any());

        // Duplicate cuisine -> 409 DUPLICATE_TAXONOMY_NAME
        when(repository.existsCategoryOrCuisineDuplicate(TaxonomyKind.CUISINE, "Việt Nam", "viet-nam", -1L))
                .thenReturn(true);
        assertThatThrownBy(() -> service.createCuisine(1L, new UpsertCategoryOrCuisineRequest("Việt Nam", 0, true)))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.DUPLICATE_TAXONOMY_NAME);

        // Update Tag renaming triggers FTS reindex on published recipes
        TaxonomyItemDto existingTag = itemDto(7L, TaxonomyKind.TAG, "Chiên", "chien", "METHOD", true, List.of());
        TaxonomyItemDto updatedTag = itemDto(7L, TaxonomyKind.TAG, "Chiên giòn", "chien-gion", "METHOD", true, List.of());
        when(repository.findItemById(TaxonomyKind.TAG, 7L))
                .thenReturn(Optional.of(existingTag))
                .thenReturn(Optional.of(updatedTag));
        when(repository.existsTagDuplicate("METHOD", "Chiên giòn", "chien-gion", 7L)).thenReturn(false);
        when(repository.findPublishedRecipeIdsForTag(7L)).thenReturn(List.of(105L));

        TaxonomyItemDto tagRes = service.updateTag(7L, 1L, new UpsertTagRequest("Chiên giòn", "METHOD", 1, true));
        assertThat(tagRes.name()).isEqualTo("Chiên giòn");
        verify(repository).updateTag(7L, "Chiên giòn", "chien-gion", "METHOD", 1, true);
        verify(searchIndexFacade).reindex(105L);
        verify(auditWriter).write(eq("TAXONOMY_UPDATED"), eq(1L), eq("TAG"), eq(7L), any());
    }

    @Test
    @DisplayName("updateIngredient emits ALLERGEN_REMOVED & INGREDIENT_REMOVED notices and reindexes published recipes on rename")
    void updateIngredientWritesDietaryNoticesAndReindexesOnRename() {
        AllergenChipDto milk = new AllergenChipDto(4L, "MILK", "Sữa");
        AllergenChipDto soy = new AllergenChipDto(8L, "SOY", "Đậu nành");
        TaxonomyItemDto before = itemDto(20L, TaxonomyKind.INGREDIENT, "Tàu hũ sữa", null, "PLANT", true, List.of(milk, soy));
        TaxonomyItemDto after = itemDto(20L, TaxonomyKind.INGREDIENT, "Đậu hũ non", null, "PLANT", false, List.of(soy));

        when(repository.findItemById(TaxonomyKind.INGREDIENT, 20L))
                .thenReturn(Optional.of(before))
                .thenReturn(Optional.of(after));
        when(repository.existsApprovedIngredientDuplicate("Đậu hũ non", 20L)).thenReturn(false);
        when(repository.allAllergensExist(Set.of(8L))).thenReturn(true);
        when(repository.findPublishedRecipeIdsForIngredient(20L)).thenReturn(List.of(105L, 109L));

        TaxonomyItemDto result = service.updateIngredient(
                20L, 1L, new UpsertIngredientRequest("Đậu hũ non", "PLANT", null, List.of(8L), false));

        assertThat(result.name()).isEqualTo("Đậu hũ non");
        assertThat(result.active()).isFalse();
        verify(repository).updateIngredient(20L, "Đậu hũ non", "PLANT", null, Set.of(8L), false);
        // Milk (4L) was removed -> ALLERGEN_REMOVED; active true -> false -> INGREDIENT_REMOVED
        verify(dietaryNoticeRepository).notifyUsersOfRemovedAllergenFromIngredient(4L, "Đậu hũ non");
        verify(dietaryNoticeRepository).notifyUsersOfRemovedIngredient(20L, "Đậu hũ non");
        verify(searchIndexFacade).reindex(105L);
        verify(searchIndexFacade).reindex(109L);
        verify(auditWriter).write(eq("TAXONOMY_DEACTIVATED"), eq(1L), eq("INGREDIENT"), eq(20L), eq(Map.of("isActive", false)));
    }

    @Test
    @DisplayName("changeStatus and deleteUnusedItem enforce 422 TAXONOMY_IN_USE guard and dietary notices")
    void changeStatusAndHardDeleteGuard() {
        TaxonomyItemDto activeIng = itemDto(30L, TaxonomyKind.INGREDIENT, "Mắm tôm", null, "SEAFOOD", true, List.of());
        TaxonomyItemDto inactiveIng = itemDto(30L, TaxonomyKind.INGREDIENT, "Mắm tôm", null, "SEAFOOD", false, List.of());
        when(repository.findItemById(TaxonomyKind.INGREDIENT, 30L))
                .thenReturn(Optional.of(activeIng))
                .thenReturn(Optional.of(inactiveIng));

        TaxonomyItemDto deactivated = service.changeStatus("ingredients", 30L, 1L, new TaxonomyStatusRequest(false));
        assertThat(deactivated.active()).isFalse();
        verify(repository).updateStatus(TaxonomyKind.INGREDIENT, 30L, false);
        verify(dietaryNoticeRepository).notifyUsersOfRemovedIngredient(30L, "Mắm tôm");
        verify(auditWriter).write(eq("TAXONOMY_DEACTIVATED"), eq(1L), eq("INGREDIENT"), eq(30L), eq(Map.of("isActive", false)));

        // Edge Case 6: Hard delete blocked with 422 TAXONOMY_IN_USE when referenced
        when(repository.findItemById(TaxonomyKind.CATEGORY, 5L))
                .thenReturn(Optional.of(itemDto(5L, TaxonomyKind.CATEGORY, "Món xào", "mon-xao", null, true, List.of())));
        when(repository.countReferences(TaxonomyKind.CATEGORY, 5L)).thenReturn(new ReferenceSummary(4L, 4L));

        assertThatThrownBy(() -> service.deleteUnusedItem("categories", 5L, 1L))
                .isInstanceOf(AdminDomainException.class)
                .satisfies(ex -> {
                    AdminDomainException domainEx = (AdminDomainException) ex;
                    assertThat(domainEx.code()).isEqualTo(AdminErrorCode.TAXONOMY_IN_USE);
                    assertThat(domainEx.getMessage()).contains("4 công thức");
                });
        verify(repository, never()).hardDelete(any(), anyLong());

        // Unused item hard-deletes cleanly
        when(repository.findItemById(TaxonomyKind.CATEGORY, 6L))
                .thenReturn(Optional.of(itemDto(6L, TaxonomyKind.CATEGORY, "Mục nháp", "muc-nhap", null, true, List.of())));
        when(repository.countReferences(TaxonomyKind.CATEGORY, 6L)).thenReturn(new ReferenceSummary(0L, 0L));

        service.deleteUnusedItem("categories", 6L, 1L);
        verify(repository).hardDelete(TaxonomyKind.CATEGORY, 6L);
    }

    @Test
    @DisplayName("createTag and createIngredient skip empty allergen lookup and validate aisle/allergens")
    void createTagAndCreateIngredientSkipEmptyAllergenCheck() {
        when(repository.existsTagDuplicate("TAG", "Ít dầu mỡ", "it-dau-mo", -1L)).thenReturn(false);
        when(repository.insertTag("Ít dầu mỡ", "it-dau-mo", "TAG", 0, true)).thenReturn(41L);
        when(repository.findItemById(TaxonomyKind.TAG, 41L))
                .thenReturn(Optional.of(itemDto(41L, TaxonomyKind.TAG, "Ít dầu mỡ", "it-dau-mo", "TAG", true, List.of())));

        TaxonomyItemDto createdTag = service.createTag(1L, new UpsertTagRequest("Ít dầu mỡ", "TAG", null, null));
        assertThat(createdTag.id()).isEqualTo(41L);

        when(repository.existsApprovedIngredientDuplicate("Hành tím Lý Sơn", -1L)).thenReturn(false);
        when(repository.insertIngredient("Hành tím Lý Sơn", "PLANT", null, Set.of(), true)).thenReturn(42L);
        when(repository.findItemById(TaxonomyKind.INGREDIENT, 42L))
                .thenReturn(Optional.of(itemDto(42L, TaxonomyKind.INGREDIENT, "Hành tím Lý Sơn", null, "PLANT", true, List.of())));

        TaxonomyItemDto createdIng = service.createIngredient(
                1L, new UpsertIngredientRequest("Hành tím Lý Sơn", "PLANT", null, null, null));
        assertThat(createdIng.id()).isEqualTo(42L);
        verify(repository, never()).allAllergensExist(Set.of());
    }

    @Test
    @DisplayName("updateCategory, updateCuisine, and validation error branches reject invalid inputs")
    void updateCategoryCuisineAndValidationBranches() {
        TaxonomyItemDto catBefore = itemDto(11L, TaxonomyKind.CATEGORY, "Món luộc", "mon-luoc", null, true, List.of());
        TaxonomyItemDto catAfter = itemDto(11L, TaxonomyKind.CATEGORY, "Món hấp", "mon-hap", null, false, List.of());
        when(repository.findItemById(TaxonomyKind.CATEGORY, 11L))
                .thenReturn(Optional.of(catBefore))
                .thenReturn(Optional.of(catAfter));
        when(repository.existsCategoryOrCuisineDuplicate(TaxonomyKind.CATEGORY, "Món hấp", "mon-hap", 11L))
                .thenReturn(false);

        TaxonomyItemDto updatedCat = service.updateCategory(
                11L, 1L, new UpsertCategoryOrCuisineRequest("Món hấp", 2, false));
        assertThat(updatedCat.active()).isFalse();
        verify(repository).updateCategoryOrCuisine(TaxonomyKind.CATEGORY, 11L, "Món hấp", "mon-hap", 2, false);
        verify(auditWriter).write(eq("TAXONOMY_DEACTIVATED"), eq(1L), eq("CATEGORY"), eq(11L), eq(Map.of("isActive", false)));

        TaxonomyItemDto cuiBefore = itemDto(12L, TaxonomyKind.CUISINE, "Thái", "thai", null, true, List.of());
        TaxonomyItemDto cuiAfter = itemDto(12L, TaxonomyKind.CUISINE, "Thái Lan", "thai-lan", null, true, List.of());
        when(repository.findItemById(TaxonomyKind.CUISINE, 12L))
                .thenReturn(Optional.of(cuiBefore))
                .thenReturn(Optional.of(cuiAfter));
        when(repository.existsCategoryOrCuisineDuplicate(TaxonomyKind.CUISINE, "Thái Lan", "thai-lan", 12L))
                .thenReturn(false);

        TaxonomyItemDto updatedCui = service.updateCuisine(
                12L, 1L, new UpsertCategoryOrCuisineRequest("Thái Lan", 1, true));
        assertThat(updatedCui.slug()).isEqualTo("thai-lan");

        // Invalid tag kind -> 400
        assertThatThrownBy(() -> service.createTag(1L, new UpsertTagRequest("Nướng", "INVALID", 0, true)))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.VALIDATION_ERROR);

        // Blank name -> 400
        assertThatThrownBy(() -> service.createCategory(1L, new UpsertCategoryOrCuisineRequest("   ", 0, true)))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.VALIDATION_ERROR);

        // Invalid aisle category -> 400
        when(repository.existsApprovedIngredientDuplicate("Sữa tươi", -1L)).thenReturn(false);
        when(repository.aisleCategoryExists(999L)).thenReturn(false);
        assertThatThrownBy(() -> service.createIngredient(
                        1L, new UpsertIngredientRequest("Sữa tươi", "DAIRY", 999L, List.of(), true)))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.VALIDATION_ERROR);

        // Invalid allergen ID -> 400
        when(repository.aisleCategoryExists(2L)).thenReturn(true);
        when(repository.allAllergensExist(Set.of(888L))).thenReturn(false);
        assertThatThrownBy(() -> service.createIngredient(
                        1L, new UpsertIngredientRequest("Sữa tươi", "DAIRY", 2L, List.of(888L), true)))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.VALIDATION_ERROR);
    }
}
