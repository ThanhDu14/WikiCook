package com.wikicook.admin.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.wikicook.admin.domain.TaxonomyKind;
import com.wikicook.admin.dto.AllergenChipDto;
import com.wikicook.admin.dto.ApproveIngredientProposalRequest;
import com.wikicook.admin.dto.IngredientProposalItemDto;
import com.wikicook.admin.dto.IngredientProposalItemDto.NearestIngredientMatchDto;
import com.wikicook.admin.dto.IngredientProposalPageDto;
import com.wikicook.admin.dto.MergeIngredientProposalRequest;
import com.wikicook.admin.dto.RejectIngredientProposalRequest;
import com.wikicook.admin.dto.TaxonomyItemDto;
import com.wikicook.admin.exception.AdminDomainException;
import com.wikicook.admin.exception.AdminErrorCode;
import com.wikicook.admin.repository.AdminIngredientProposalRepository;
import com.wikicook.admin.repository.AdminIngredientProposalRepository.IngredientRecord;
import com.wikicook.admin.repository.DietaryNoticeWriteRepository;
import com.wikicook.auth.api.AuditWriter;
import com.wikicook.search.api.RecipeSearchIndexFacade;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class IngredientProposalServiceTest {

    @Mock
    private AdminIngredientProposalRepository repository;

    @Mock
    private DietaryNoticeWriteRepository dietaryNoticeRepository;

    @Mock
    private RecipeSearchIndexFacade searchIndexFacade;

    @Mock
    private AuditWriter auditWriter;

    private IngredientProposalService service;

    @BeforeEach
    void setUp() {
        service = new IngredientProposalService(
                repository, dietaryNoticeRepository, searchIndexFacade, auditWriter);
    }

    private static TaxonomyItemDto sampleTaxonomyDto(long id, String name) {
        return new TaxonomyItemDto(
                id,
                TaxonomyKind.INGREDIENT,
                name,
                null,
                "PLANT",
                1L,
                "Rau củ",
                List.of(new AllergenChipDto(2L, "PEANUT", "Đậu phộng")),
                1L,
                2L,
                true,
                0,
                Instant.now());
    }

    @Test
    @DisplayName("listProposals returns paginated FIFO proposals with nearest pg_trgm match")
    void listProposalsReturnsPaginatedQueue() {
        IngredientProposalItemDto item = new IngredientProposalItemDto(
                45L,
                "ngò om",
                new NearestIngredientMatchDto(12L, "Ngò om (rau om)", 0.72),
                List.of(),
                200L,
                "Đầu bếp Mai",
                Instant.now());
        when(repository.findProposedQueue(0, 20)).thenReturn(List.of(item));
        when(repository.countProposedQueue()).thenReturn(1L);

        IngredientProposalPageDto page = service.listProposals(0, 20);

        assertThat(page.items()).containsExactly(item);
        assertThat(page.totalElements()).isEqualTo(1L);
        assertThat(page.totalPages()).isEqualTo(1);
    }

    @Test
    @DisplayName("approveProposal transitions PROPOSED -> APPROVED, reindexes published recipes and writes audit log")
    void approveProposalSucceedsAndReindexes() {
        IngredientRecord proposal = new IngredientRecord(45L, "rau ngò om", "PROPOSED", true);
        when(repository.findIngredientById(45L)).thenReturn(Optional.of(proposal));
        when(repository.existsApprovedNormalizedName("Rau ngò om", 45L)).thenReturn(false);
        when(repository.aisleCategoryExists(1L)).thenReturn(true);
        when(repository.allAllergensExist(List.of(2L))).thenReturn(true);
        when(repository.approveProposal(45L, "Rau ngò om", "PLANT", 1L, List.of(2L))).thenReturn(true);
        when(repository.findPublishedRecipeIdsUsingIngredient(45L)).thenReturn(List.of(105L, 106L));
        when(repository.findIngredientTaxonomyItem(45L)).thenReturn(Optional.of(sampleTaxonomyDto(45L, "Rau ngò om")));

        TaxonomyItemDto dto = service.approveProposal(
                45L, 10L, new ApproveIngredientProposalRequest("Rau ngò om", "PLANT", 1L, List.of(2L)));

        assertThat(dto.id()).isEqualTo(45L);
        assertThat(dto.name()).isEqualTo("Rau ngò om");
        verify(searchIndexFacade).reindex(105L);
        verify(searchIndexFacade).reindex(106L);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Map<String, Object>> detailsCaptor = ArgumentCaptor.forClass(Map.class);
        verify(auditWriter).write(
                eq("INGREDIENT_PROPOSAL_APPROVED"), eq(10L), eq("INGREDIENT"), eq(45L), detailsCaptor.capture());
        assertThat(detailsCaptor.getValue())
                .containsEntry("kind", "PLANT")
                .containsEntry("aisleCategoryId", 1L)
                .doesNotContainKeys("email", "displayName");
    }

    @Test
    @DisplayName("approveProposal rejects duplicate approved name (409) and already-decided proposal (409)")
    void approveProposalHandlesDuplicateAndConflict() {
        IngredientRecord proposal = new IngredientRecord(45L, "ngò om", "PROPOSED", true);
        when(repository.findIngredientById(45L)).thenReturn(Optional.of(proposal));
        when(repository.existsApprovedNormalizedName("Ngò om", 45L)).thenReturn(true);

        assertThatThrownBy(() -> service.approveProposal(
                45L, 10L, new ApproveIngredientProposalRequest("Ngò om", "PLANT", null, List.of())))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.DUPLICATE_TAXONOMY_NAME);

        IngredientRecord alreadyApproved = new IngredientRecord(46L, "húng quế", "APPROVED", true);
        when(repository.findIngredientById(46L)).thenReturn(Optional.of(alreadyApproved));

        assertThatThrownBy(() -> service.approveProposal(
                46L, 10L, new ApproveIngredientProposalRequest("Húng quế", "PLANT", null, List.of())))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.MODERATION_CONFLICT);
    }

    @Test
    @DisplayName("mergeProposal writes INGREDIENT_MERGED dietary_notices BEFORE repointing/deleting, reindexes and audits")
    void mergeProposalWritesDietaryNoticesBeforeRepointingAndDeleting() {
        IngredientRecord proposal = new IngredientRecord(45L, "ngò om", "PROPOSED", true);
        IngredientRecord target = new IngredientRecord(12L, "Rau om", "APPROVED", true);
        when(repository.findIngredientById(45L)).thenReturn(Optional.of(proposal));
        when(repository.findIngredientById(12L)).thenReturn(Optional.of(target));
        when(repository.findAllRecipeIdsUsingIngredient(45L)).thenReturn(List.of(105L, 107L));
        when(repository.findPublishedRecipeIdsUsingIngredient(45L)).thenReturn(List.of(105L));
        when(repository.mergeProposalIntoTarget(45L, 12L)).thenReturn(true);
        when(repository.findIngredientTaxonomyItem(12L)).thenReturn(Optional.of(sampleTaxonomyDto(12L, "Rau om")));

        TaxonomyItemDto merged = service.mergeProposal(45L, 10L, new MergeIngredientProposalRequest(12L));

        assertThat(merged.id()).isEqualTo(12L);
        InOrder inOrder = Mockito.inOrder(dietaryNoticeRepository, repository, searchIndexFacade, auditWriter);
        inOrder.verify(dietaryNoticeRepository).notifyUsersOfMergedIngredient(45L, "ngò om", "Rau om");
        inOrder.verify(repository).mergeProposalIntoTarget(45L, 12L);
        inOrder.verify(searchIndexFacade).reindex(105L);
        inOrder.verify(auditWriter).write(
                eq("INGREDIENT_PROPOSAL_MERGED"),
                eq(10L),
                eq("INGREDIENT"),
                eq(12L),
                eq(Map.of("mergedProposalId", 45L, "affectedRecipes", 2)));
    }

    @Test
    @DisplayName("mergeProposal rejects self-merge or non-APPROVED target")
    void mergeProposalRejectsInvalidTargets() {
        assertThatThrownBy(() -> service.mergeProposal(45L, 10L, new MergeIngredientProposalRequest(45L)))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.VALIDATION_ERROR);

        IngredientRecord proposal = new IngredientRecord(45L, "ngò om", "PROPOSED", true);
        IngredientRecord nonApproved = new IngredientRecord(99L, "khác", "PROPOSED", true);
        when(repository.findIngredientById(45L)).thenReturn(Optional.of(proposal));
        when(repository.findIngredientById(99L)).thenReturn(Optional.of(nonApproved));

        assertThatThrownBy(() -> service.mergeProposal(45L, 10L, new MergeIngredientProposalRequest(99L)))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.VALIDATION_ERROR);

        verify(repository, never()).mergeProposalIntoTarget(anyLong(), anyLong());
    }

    @Test
    @DisplayName("rejectProposal marks REJECTED, sends referencing PENDING recipes to REVISION_REQUESTED and writes dietary_notices")
    void rejectProposalTransitionsPendingRecipesAndWritesDietaryNotices() {
        IngredientRecord proposal = new IngredientRecord(45L, "bột thần kỳ", "PROPOSED", true);
        when(repository.findIngredientById(45L)).thenReturn(Optional.of(proposal));
        when(repository.rejectProposalAndReturnAffectedPendingRecipes(
                eq(45L), eq(10L), anyString())).thenReturn(List.of(105L, 108L));

        service.rejectProposal(45L, 10L, new RejectIngredientProposalRequest("Nguyên liệu không có thật trong ẩm thực"));

        verify(dietaryNoticeRepository).notifyUsersOfRemovedIngredient(45L, "bột thần kỳ");
        verify(auditWriter).write(
                eq("INGREDIENT_PROPOSAL_REJECTED"),
                eq(10L),
                eq("INGREDIENT"),
                eq(45L),
                eq(Map.of(
                        "reason", "Nguyên liệu không có thật trong ẩm thực",
                        "affectedPendingRecipes", 2)));
    }

    @Test
    @DisplayName("Covers canonicalName fallback, validation errors and 404 missing proposal")
    void coversValidationBranchesAndCanonicalNameFallback() {
        IngredientRecord proposal = new IngredientRecord(45L, "Lá chúc", "PROPOSED", true);
        when(repository.findIngredientById(45L)).thenReturn(Optional.of(proposal));
        when(repository.existsApprovedNormalizedName("Lá chúc", 45L)).thenReturn(false);
        when(repository.approveProposal(45L, "Lá chúc", "PLANT", null, List.of())).thenReturn(true);
        when(repository.findPublishedRecipeIdsUsingIngredient(45L)).thenReturn(List.of());
        when(repository.findIngredientTaxonomyItem(45L)).thenReturn(Optional.of(sampleTaxonomyDto(45L, "Lá chúc")));

        TaxonomyItemDto fallbackApproved = service.approveProposal(
                45L, 10L, new ApproveIngredientProposalRequest("   ", "PLANT", null, null));
        assertThat(fallbackApproved.name()).isEqualTo("Lá chúc");
        verify(repository, never()).allAllergensExist(List.of());

        assertThatThrownBy(() -> service.approveProposal(
                45L, 10L, new ApproveIngredientProposalRequest(null, "INVALID_KIND", null, null)))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.VALIDATION_ERROR);

        when(repository.aisleCategoryExists(999L)).thenReturn(false);
        assertThatThrownBy(() -> service.approveProposal(
                45L, 10L, new ApproveIngredientProposalRequest("Lá chúc", "PLANT", 999L, null)))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.VALIDATION_ERROR);

        when(repository.allAllergensExist(List.of(777L))).thenReturn(false);
        assertThatThrownBy(() -> service.approveProposal(
                45L, 10L, new ApproveIngredientProposalRequest("Lá chúc", "PLANT", null, List.of(777L))))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.VALIDATION_ERROR);

        assertThatThrownBy(() -> service.rejectProposal(45L, 10L, new RejectIngredientProposalRequest("abc")))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.VALIDATION_ERROR);

        when(repository.findIngredientById(404L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.rejectProposal(404L, 10L, new RejectIngredientProposalRequest("Lý do hợp lệ")))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.RESOURCE_NOT_FOUND);
    }
}
