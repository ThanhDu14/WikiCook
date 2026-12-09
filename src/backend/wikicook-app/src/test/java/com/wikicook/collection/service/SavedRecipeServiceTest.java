package com.wikicook.collection.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.wikicook.collection.domain.CollectionRow;
import com.wikicook.collection.exception.CollectionException;
import com.wikicook.collection.exception.ProblemCode;
import com.wikicook.collection.repository.CollectionReadRepository;
import com.wikicook.collection.repository.CollectionReadRepository.RecipeInfo;
import com.wikicook.collection.repository.CollectionRecipeRepository;
import com.wikicook.collection.repository.CollectionRecipeRepository.Membership;
import com.wikicook.collection.repository.CollectionRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Rules of the service with the repositories mocked; the same rules run on the database in {@code SavedRecipeIT}. */
class SavedRecipeServiceTest {

    static final Instant NOW = Instant.parse("2026-12-05T10:00:00Z");
    static final long USER = 7;
    static final CollectionRow DEFAULT = new CollectionRow(1, USER, "Đã lưu", true, NOW, NOW);

    CollectionService collections = mock(CollectionService.class);
    CollectionRepository rows = mock(CollectionRepository.class);
    CollectionRecipeRepository items = mock(CollectionRecipeRepository.class);
    CollectionReadRepository read = mock(CollectionReadRepository.class);
    SavedRecipeService service;

    @BeforeEach
    void setUp() {
        when(collections.lockDefault(USER)).thenReturn(DEFAULT);
        service = new SavedRecipeService(collections, rows, items, read, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    @DisplayName("save of a PUBLISHED recipe writes one default item with the title as the saved name")
    void savePublished() {
        when(read.recipeInfo(5)).thenReturn(Optional.of(new RecipeInfo(5, "Bún bò", "PUBLISHED")));
        when(items.membershipsOf(USER, 5)).thenReturn(List.of());
        when(items.count(1)).thenReturn(10);
        when(read.listsHolding(anyLong(), any())).thenReturn(java.util.Map.of());

        service.save(USER, 5);

        verify(items).insertIfAbsent(1, 5, "Bún bò", NOW);
    }

    @Test
    @DisplayName("save of an already saved recipe writes nothing, even when it is archived since")
    void saveAgainIsNoop() {
        when(read.recipeInfo(5)).thenReturn(Optional.of(new RecipeInfo(5, "Bún bò", "ARCHIVED")));
        when(items.membershipsOf(USER, 5)).thenReturn(List.of(new Membership(1, true, NOW)));
        when(read.listsHolding(anyLong(), any())).thenReturn(java.util.Map.of());

        service.save(USER, 5);

        verify(items, never()).insertIfAbsent(anyLong(), anyLong(), anyString(), any());
    }

    @Test
    @DisplayName("save of a recipe that is not PUBLISHED is refused with RECIPE_UNAVAILABLE")
    void saveArchivedRefused() {
        when(read.recipeInfo(5)).thenReturn(Optional.of(new RecipeInfo(5, "Bún bò", "ARCHIVED")));
        when(items.membershipsOf(USER, 5)).thenReturn(List.of());

        assertThatThrownBy(() -> service.save(USER, 5)).isInstanceOf(CollectionException.class)
                .extracting(e -> ((CollectionException) e).code()).isEqualTo(ProblemCode.RECIPE_UNAVAILABLE);
        verify(items, never()).insertIfAbsent(anyLong(), anyLong(), anyString(), any());
    }

    @Test
    @DisplayName("the 1,001st saved recipe is refused with SAVED_LIST_FULL")
    void savedListFull() {
        when(read.recipeInfo(5)).thenReturn(Optional.of(new RecipeInfo(5, "Bún bò", "PUBLISHED")));
        when(items.membershipsOf(USER, 5)).thenReturn(List.of());
        when(items.count(1)).thenReturn(1000);

        assertThatThrownBy(() -> service.save(USER, 5)).extracting(e -> ((CollectionException) e).code())
                .isEqualTo(ProblemCode.SAVED_LIST_FULL);
    }

    @Test
    @DisplayName("unsave of a recipe that is not saved returns an empty snapshot and deletes nothing")
    void unsaveNotSaved() {
        when(items.membershipsOf(USER, 5)).thenReturn(List.of());

        var snapshot = service.unsave(USER, 5);

        assertThat(snapshot.savedAt()).isNull();
        verify(items, never()).deleteFromAllLists(anyLong(), any());
    }

    @Test
    @DisplayName("status of more than 50 recipes is a validation error")
    void statusBatchLimit() {
        var ids = java.util.stream.LongStream.rangeClosed(1, 51).boxed().toList();
        assertThatThrownBy(() -> service.statuses(USER, ids)).extracting(e -> ((CollectionException) e).code())
                .isEqualTo(ProblemCode.VALIDATION_ERROR);
    }
}
