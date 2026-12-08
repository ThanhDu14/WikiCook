package com.wikicook.recipe.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.wikicook.recipe.domain.Recipe;
import com.wikicook.recipe.domain.RecipeStatus;
import com.wikicook.recipe.domain.RecipeStatusHistory;
import com.wikicook.recipe.dto.IssueDto;
import com.wikicook.recipe.dto.RecipeDraftDto;
import com.wikicook.recipe.repository.RecipeRepository;
import com.wikicook.recipe.repository.RecipeStatusHistoryRepository;
import com.wikicook.recipe.service.RecipeDocuments.Stored;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

/** Author transitions of week 7 (research R10, FR-023, FR-025, FR-029, FR-030; T019). */
@ExtendWith(MockitoExtension.class)
class RecipeLifecycleServiceTest {

    static final long AUTHOR = 7;
    static final long RECIPE = 40;
    static final Instant NOW = Instant.parse("2026-11-09T03:00:00Z");

    @Mock
    RecipeRepository recipes;

    @Mock
    RecipeStatusHistoryRepository history;

    @Mock
    RecipeDocuments documents;

    @Mock
    Stored stored;

    @Mock
    RecipeDraftDto dto;

    RecipeLifecycleService service;

    @BeforeEach
    void setUp() {
        service = new RecipeLifecycleService(recipes, history, documents, Clock.fixed(NOW, ZoneOffset.UTC));
        lenient().when(documents.load(any())).thenReturn(stored);
        lenient().when(documents.toDto(any(), any())).thenReturn(dto);
        lenient().when(documents.toDto(any())).thenReturn(dto);
    }

    static Recipe recipe(RecipeStatus status, int version) {
        Recipe recipe = new Recipe(AUTHOR, UUID.randomUUID(), NOW.minusSeconds(3600));
        ReflectionTestUtils.setField(recipe, "id", RECIPE);
        ReflectionTestUtils.setField(recipe, "status", status);
        ReflectionTestUtils.setField(recipe, "version", version);
        return recipe;
    }

    Recipe given(RecipeStatus status, int version) {
        Recipe recipe = recipe(status, version);
        when(recipes.findById(RECIPE)).thenReturn(Optional.of(recipe));
        return recipe;
    }

    static RecipeException thrown(Runnable call) {
        try {
            call.run();
        } catch (RecipeException e) {
            return e;
        }
        throw new AssertionError("expected a RecipeException");
    }

    RecipeStatusHistory savedHistory() {
        ArgumentCaptor<RecipeStatusHistory> row = ArgumentCaptor.forClass(RecipeStatusHistory.class);
        verify(history).save(row.capture());
        return row.getValue();
    }

    @Test
    void submitCompleteMovesToPending() {
        Recipe recipe = given(RecipeStatus.DRAFT, 3);
        when(documents.issues(stored)).thenReturn(List.of());

        assertThat(service.submit(RECIPE, AUTHOR, 3)).isSameAs(dto);

        assertThat(recipe.getStatus()).isEqualTo(RecipeStatus.PENDING);
        assertThat(recipe.getSubmittedAt()).isEqualTo(NOW);
        RecipeStatusHistory row = savedHistory();
        assertThat(row.getRecipeId()).isEqualTo(RECIPE);
        assertThat(row.getFromStatus()).isEqualTo(RecipeStatus.DRAFT);
        assertThat(row.getToStatus()).isEqualTo(RecipeStatus.PENDING);
        assertThat(row.getActorId()).isEqualTo(AUTHOR);
        assertThat(row.getCreatedAt()).isEqualTo(NOW);
        verify(recipes).saveAndFlush(recipe);
    }

    @Test
    void submitWithOnlyWarningsIsAllowed() {
        Recipe recipe = given(RecipeStatus.DRAFT, 0);
        when(documents.issues(stored)).thenReturn(List.of(new IssueDto(2, "ingredients[1].ingredientId",
                RecipeValidator.DUPLICATE_INGREDIENT)));

        service.submit(RECIPE, AUTHOR, 0);

        assertThat(recipe.getStatus()).isEqualTo(RecipeStatus.PENDING);
    }

    @Test
    void submitIncompleteReturnsIssues() {
        Recipe recipe = given(RecipeStatus.DRAFT, 0);
        List<IssueDto> issues = List.of(new IssueDto(1, "cover", RecipeValidator.REQUIRED));
        when(documents.issues(stored)).thenReturn(issues);

        RecipeException e = thrown(() -> service.submit(RECIPE, AUTHOR, 0));

        assertThat(e.status()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        assertThat(e.code()).isEqualTo("INCOMPLETE");
        assertThat(e.properties()).containsEntry("issues", issues);
        assertThat(recipe.getStatus()).isEqualTo(RecipeStatus.DRAFT);
        verify(history, never()).save(any());
    }

    @Test
    void submitTwice() {
        given(RecipeStatus.PENDING, 4);

        assertThat(service.submit(RECIPE, AUTHOR, 3)).isSameAs(dto);

        verify(history, never()).save(any());
        verify(recipes, never()).saveAndFlush(any());
    }

    @Test
    void resubmitAfterRevisionRequestedMovesToPending() {
        Recipe recipe = given(RecipeStatus.REVISION_REQUESTED, 2);
        when(documents.issues(stored)).thenReturn(List.of());

        service.submit(RECIPE, AUTHOR, 2);

        assertThat(recipe.getStatus()).isEqualTo(RecipeStatus.PENDING);
        assertThat(savedHistory().getFromStatus()).isEqualTo(RecipeStatus.REVISION_REQUESTED);
    }

    @ParameterizedTest
    @EnumSource(value = RecipeStatus.class, names = {"PUBLISHED", "REJECTED", "ARCHIVED"})
    void refusesOtherTransitions(RecipeStatus status) {
        given(status, 0);

        RecipeException submit = thrown(() -> service.submit(RECIPE, AUTHOR, 0));

        assertThat(submit.status()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(submit.code()).isEqualTo("INVALID_TRANSITION");
        verify(history, never()).save(any());
    }

    @Test
    void staleVersionOnSubmitIsAConflict() {
        given(RecipeStatus.DRAFT, 5);

        RecipeException e = thrown(() -> service.submit(RECIPE, AUTHOR, 4));

        assertThat(e.code()).isEqualTo("VERSION_CONFLICT");
        assertThat(e.properties()).containsEntry("current", dto);
    }

    @Test
    void otherAuthorsAndMissingRecipesAreNotFound() {
        Recipe theirs = recipe(RecipeStatus.DRAFT, 0);
        ReflectionTestUtils.setField(theirs, "authorId", 99L);
        when(recipes.findById(RECIPE)).thenReturn(Optional.of(theirs));
        assertThat(thrown(() -> service.submit(RECIPE, AUTHOR, 0)).code()).isEqualTo("NOT_FOUND");

        when(recipes.findById(RECIPE)).thenReturn(Optional.empty());
        assertThat(thrown(() -> service.submit(RECIPE, AUTHOR, 0)).status()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void submitLimit() {
        given(RecipeStatus.DRAFT, 0);
        lenient().when(documents.issues(stored)).thenReturn(List.of());
        Instant windowStart = NOW.minus(Duration.ofHours(24));
        when(history.countByActorIdAndToStatusAndCreatedAtAfter(AUTHOR, RecipeStatus.PENDING, windowStart))
                .thenReturn(10L);
        RecipeStatusHistory oldest = new RecipeStatusHistory(1, RecipeStatus.DRAFT, RecipeStatus.PENDING, AUTHOR,
                NOW.minus(Duration.ofHours(20)));
        when(history.findFirstByActorIdAndToStatusAndCreatedAtAfterOrderByCreatedAtAsc(AUTHOR, RecipeStatus.PENDING,
                windowStart)).thenReturn(Optional.of(oldest));

        RecipeException e = thrown(() -> service.submit(RECIPE, AUTHOR, 0));

        assertThat(e.status()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(e.code()).isEqualTo("SUBMIT_LIMIT");
        assertThat(e.properties()).containsEntry("retryAt", "2026-11-09T07:00:00Z");
        verify(history, never()).save(any());
    }

    @Test
    void ninthAndTenthSubmissionsAreAllowed() {
        Recipe recipe = given(RecipeStatus.DRAFT, 0);
        when(documents.issues(stored)).thenReturn(List.of());
        when(history.countByActorIdAndToStatusAndCreatedAtAfter(eq(AUTHOR), eq(RecipeStatus.PENDING), any()))
                .thenReturn(9L);

        service.submit(RECIPE, AUTHOR, 0);

        assertThat(recipe.getStatus()).isEqualTo(RecipeStatus.PENDING);
    }

    @Test
    void createWritesTheDraftAndAHistoryRow() {
        UUID clientDraftId = UUID.randomUUID();
        Recipe created = recipe(RecipeStatus.DRAFT, 0);
        when(recipes.findByAuthorIdAndClientDraftId(AUTHOR, clientDraftId))
                .thenReturn(Optional.empty(), Optional.of(created));
        when(recipes.countByAuthorIdAndStatus(AUTHOR, RecipeStatus.DRAFT)).thenReturn(19L);
        when(recipes.insertIfAbsent(AUTHOR, clientDraftId, NOW)).thenReturn(1);

        RecipeLifecycleService.Created result = service.create(AUTHOR, clientDraftId);

        assertThat(result.created()).isTrue();
        assertThat(result.draft()).isSameAs(dto);
        RecipeStatusHistory row = savedHistory();
        assertThat(row.getFromStatus()).isNull();
        assertThat(row.getToStatus()).isEqualTo(RecipeStatus.DRAFT);
    }

    @Test
    void createWithAKnownClientDraftIdReturnsTheExistingDraft() {
        UUID clientDraftId = UUID.randomUUID();
        when(recipes.findByAuthorIdAndClientDraftId(AUTHOR, clientDraftId))
                .thenReturn(Optional.of(recipe(RecipeStatus.DRAFT, 2)));

        RecipeLifecycleService.Created result = service.create(AUTHOR, clientDraftId);

        assertThat(result.created()).isFalse();
        verify(recipes, never()).insertIfAbsent(anyLong(), any(), any());
        verify(recipes, never()).countByAuthorIdAndStatus(anyLong(), any());
    }

    @Test
    void createThatLostARaceIsNotCreated() {
        UUID clientDraftId = UUID.randomUUID();
        when(recipes.findByAuthorIdAndClientDraftId(AUTHOR, clientDraftId))
                .thenReturn(Optional.empty(), Optional.of(recipe(RecipeStatus.DRAFT, 0)));
        when(recipes.insertIfAbsent(AUTHOR, clientDraftId, NOW)).thenReturn(0);

        assertThat(service.create(AUTHOR, clientDraftId).created()).isFalse();
        verify(history, never()).save(any());
    }

    @Test
    void draftLimit() {
        UUID clientDraftId = UUID.randomUUID();
        when(recipes.findByAuthorIdAndClientDraftId(AUTHOR, clientDraftId)).thenReturn(Optional.empty());
        when(recipes.countByAuthorIdAndStatus(AUTHOR, RecipeStatus.DRAFT)).thenReturn(20L);

        RecipeException e = thrown(() -> service.create(AUTHOR, clientDraftId));

        assertThat(e.status()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(e.code()).isEqualTo("DRAFT_LIMIT");
        verify(recipes, never()).insertIfAbsent(anyLong(), any(), any());
    }

    @Test
    void withdraw() {
        Recipe recipe = given(RecipeStatus.PENDING, 4);

        assertThat(service.withdraw(RECIPE, AUTHOR)).isSameAs(dto);

        assertThat(recipe.getStatus()).isEqualTo(RecipeStatus.DRAFT);
        assertThat(recipe.getUpdatedAt()).isEqualTo(NOW);
        RecipeStatusHistory row = savedHistory();
        assertThat(row.getFromStatus()).isEqualTo(RecipeStatus.PENDING);
        assertThat(row.getToStatus()).isEqualTo(RecipeStatus.DRAFT);
        assertThat(row.getActorId()).isEqualTo(AUTHOR);
        verify(recipes).saveAndFlush(recipe);
    }

    @Test
    void withdrawWhenAlreadyDraftIsIdempotent() {
        given(RecipeStatus.DRAFT, 2);

        assertThat(service.withdraw(RECIPE, AUTHOR)).isSameAs(dto);

        verify(history, never()).save(any());
        verify(recipes, never()).saveAndFlush(any());
    }

    @ParameterizedTest
    @EnumSource(value = RecipeStatus.class, names = {"PUBLISHED", "REJECTED", "ARCHIVED", "REVISION_REQUESTED"})
    void withdrawRefusesOtherStatuses(RecipeStatus status) {
        given(status, 0);

        RecipeException e = thrown(() -> service.withdraw(RECIPE, AUTHOR));

        assertThat(e.status()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(e.code()).isEqualTo("INVALID_TRANSITION");
    }

    @Test
    void withdrawOfAnotherAuthorsRecipeIsNotFound() {
        Recipe theirs = recipe(RecipeStatus.PENDING, 0);
        ReflectionTestUtils.setField(theirs, "authorId", 99L);
        when(recipes.findById(RECIPE)).thenReturn(Optional.of(theirs));

        assertThat(thrown(() -> service.withdraw(RECIPE, AUTHOR)).code()).isEqualTo("NOT_FOUND");
    }

    @Test
    void statusHelpers() {
        assertThatThrownBy(() -> thrown(() -> { })).isInstanceOf(AssertionError.class);
        assertThat(RecipeStatus.REVISION_REQUESTED.editableByAuthor()).isTrue();
        assertThat(RecipeStatus.PENDING.editableByAuthor()).isFalse();
    }
}
