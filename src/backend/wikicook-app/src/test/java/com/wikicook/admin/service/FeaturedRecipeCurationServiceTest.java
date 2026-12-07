package com.wikicook.admin.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.wikicook.admin.dto.CandidateRecipeDto;
import com.wikicook.admin.dto.FeaturedRecipeAdminItemDto;
import com.wikicook.admin.dto.PinFeaturedRecipeRequest;
import com.wikicook.admin.dto.ReorderFeaturedRecipesRequest;
import com.wikicook.admin.exception.AdminDomainException;
import com.wikicook.admin.exception.AdminErrorCode;
import com.wikicook.admin.repository.AdminFeaturedRecipeRepository;
import com.wikicook.admin.repository.AdminFeaturedRecipeRepository.RecipePinState;
import com.wikicook.auth.api.AuditWriter;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FeaturedRecipeCurationServiceTest {

    @Mock
    private AdminFeaturedRecipeRepository repository;

    @Mock
    private AuditWriter auditWriter;

    private FeaturedRecipeCurationService service;

    @BeforeEach
    void setUp() {
        service = new FeaturedRecipeCurationService(repository, auditWriter);
    }

    private static FeaturedRecipeAdminItemDto featuredItem(long recipeId, int position, String title) {
        return new FeaturedRecipeAdminItemDto(
                recipeId, position, title, "Chef Chung", null, new BigDecimal("4.80"), 12, Instant.now());
    }

    @Test
    @DisplayName("listFeatured and searchCandidates clamp limit to 1..20 and normalize blank query")
    void listFeaturedAndSearchCandidatesClampParameters() {
        FeaturedRecipeAdminItemDto item = featuredItem(10L, 1, "Phở bò Hà Nội");
        when(repository.findFeaturedRecipes()).thenReturn(List.of(item));
        assertThat(service.listFeatured()).containsExactly(item);

        CandidateRecipeDto candidate = new CandidateRecipeDto(
                25L, "Bún bò Huế", "Chef Chung", new BigDecimal("4.90"), 30, Instant.now());
        when(repository.searchCandidates("bún bò", 20)).thenReturn(List.of(candidate));
        when(repository.searchCandidates(null, 1)).thenReturn(List.of());

        assertThat(service.searchCandidates("  bún bò  ", 50)).containsExactly(candidate);
        assertThat(service.searchCandidates("   ", 0)).isEmpty();
    }

    @Test
    @DisplayName("pinRecipe enforces 1..10 range, PUBLISHED status (422), slot collision (409), and max-10 limit (422)")
    void pinRecipeEnforcesPublishedStatusSlotCollisionAndMaxTenLimit() {
        assertThatThrownBy(() -> service.pinRecipe(1L, new PinFeaturedRecipeRequest(100L, 11)))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.VALIDATION_ERROR);

        when(repository.findRecipePinState(999L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.pinRecipe(1L, new PinFeaturedRecipeRequest(999L, 1)))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.RESOURCE_NOT_FOUND);

        when(repository.findRecipePinState(101L))
                .thenReturn(Optional.of(new RecipePinState(101L, "PENDING", null)));
        assertThatThrownBy(() -> service.pinRecipe(1L, new PinFeaturedRecipeRequest(101L, 1)))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.FEATURED_LIMIT_EXCEEDED);

        when(repository.findRecipePinState(102L))
                .thenReturn(Optional.of(new RecipePinState(102L, "PUBLISHED", null)));
        when(repository.countFeatured()).thenReturn(2);
        when(repository.findOccupantAtPosition(1)).thenReturn(Optional.of(200L));
        assertThatThrownBy(() -> service.pinRecipe(1L, new PinFeaturedRecipeRequest(102L, 1)))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.MODERATION_CONFLICT);

        when(repository.findRecipePinState(103L))
                .thenReturn(Optional.of(new RecipePinState(103L, "PUBLISHED", null)));
        when(repository.countFeatured()).thenReturn(10);
        assertThatThrownBy(() -> service.pinRecipe(1L, new PinFeaturedRecipeRequest(103L, 5)))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.FEATURED_LIMIT_EXCEEDED);

        FeaturedRecipeAdminItemDto pinned = featuredItem(104L, 2, "Cơm tấm sườn bì chả");
        when(repository.findRecipePinState(104L))
                .thenReturn(Optional.of(new RecipePinState(104L, "PUBLISHED", null)));
        when(repository.findOccupantAtPosition(2)).thenReturn(Optional.empty());
        when(repository.countFeatured()).thenReturn(3);
        when(repository.findFeaturedRecipes()).thenReturn(List.of(pinned));

        List<FeaturedRecipeAdminItemDto> result = service.pinRecipe(1L, new PinFeaturedRecipeRequest(104L, 2));
        assertThat(result).containsExactly(pinned);
        verify(repository).updateFeaturedPosition(104L, 2);
        verify(auditWriter).write(eq("RECIPE_FEATURED"), eq(1L), eq("RECIPE"), eq(104L), any());
    }

    @Test
    @DisplayName("reorderRecipes clears existing slots before assigning 1..N and rejects duplicates or non-PUBLISHED")
    void reorderClearsPositionsBeforeAssigningAndValidatesDuplicatesAndStatus() {
        assertThatThrownBy(() -> service.reorderRecipes(1L, new ReorderFeaturedRecipesRequest(List.of(10L, 10L))))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.VALIDATION_ERROR);

        when(repository.findRecipePinStates(List.of(10L, 11L))).thenReturn(Map.of(
                10L, new RecipePinState(10L, "PUBLISHED", 1),
                11L, new RecipePinState(11L, "ARCHIVED", null)));
        assertThatThrownBy(() -> service.reorderRecipes(1L, new ReorderFeaturedRecipesRequest(List.of(10L, 11L))))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.FEATURED_LIMIT_EXCEEDED);

        when(repository.findRecipePinStates(List.of(20L, 10L))).thenReturn(Map.of(
                20L, new RecipePinState(20L, "PUBLISHED", 2),
                10L, new RecipePinState(10L, "PUBLISHED", 1)));
        FeaturedRecipeAdminItemDto first = featuredItem(20L, 1, "Bánh xèo miền Tây");
        FeaturedRecipeAdminItemDto second = featuredItem(10L, 2, "Phở bò Hà Nội");
        when(repository.findFeaturedRecipes()).thenReturn(List.of(first, second));

        List<FeaturedRecipeAdminItemDto> reordered =
                service.reorderRecipes(1L, new ReorderFeaturedRecipesRequest(List.of(20L, 10L)));
        assertThat(reordered).containsExactly(first, second);

        InOrder inOrder = inOrder(repository, auditWriter);
        inOrder.verify(repository).clearAllFeaturedPositions();
        inOrder.verify(repository).updateFeaturedPosition(20L, 1);
        inOrder.verify(repository).updateFeaturedPosition(10L, 2);
        inOrder.verify(auditWriter).write(eq("RECIPE_FEATURED"), eq(1L), eq("RECIPE"), isNull(), any());
    }

    @Test
    @DisplayName("unpinRecipe sets featured_position = NULL and returns 404 when recipe is not currently pinned")
    void unpinClearsFeaturedPositionAndWritesAuditLog() {
        when(repository.findRecipePinState(55L))
                .thenReturn(Optional.of(new RecipePinState(55L, "PUBLISHED", null)));
        assertThatThrownBy(() -> service.unpinRecipe(55L, 1L))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.RESOURCE_NOT_FOUND);

        when(repository.findRecipePinState(56L))
                .thenReturn(Optional.of(new RecipePinState(56L, "PUBLISHED", 3)));
        service.unpinRecipe(56L, 1L);

        verify(repository).updateFeaturedPosition(56L, null);
        verify(auditWriter).write(eq("RECIPE_FEATURED"), eq(1L), eq("RECIPE"), eq(56L), any());
    }
}
