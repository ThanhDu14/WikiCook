package com.wikicook.aiplanner.embedding;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.wikicook.ai.AiUnavailableException;
import com.wikicook.ai.config.AiAsyncConfig;
import com.wikicook.ai.embedding.EmbeddingClient;
import com.wikicook.ai.embedding.EmbeddingTask;
import com.wikicook.aiplanner.repository.RecipeEmbeddingRepository;
import com.wikicook.aiplanner.repository.RecipeEmbeddingRepository.PublishedRecipe;
import com.wikicook.common.event.RecipeArchivedEvent;
import com.wikicook.common.event.RecipePublishedEvent;
import com.wikicook.common.event.RecipeRevisionApprovedEvent;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.scheduling.annotation.Async;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@ExtendWith(MockitoExtension.class)
class RecipeEmbeddingEventListenerTest {

    @Mock
    private RecipeEmbeddingRepository embeddings;

    @Mock
    private EmbeddingClient client;

    private final EmbeddingTextBuilder textBuilder = new EmbeddingTextBuilder();
    private RecipeEmbeddingEventListener listener;

    @BeforeEach
    void setUp() {
        listener = new RecipeEmbeddingEventListener(embeddings, textBuilder, client);
    }

    private static RecipeEmbeddingSource sampleSource(long recipeId, String title) {
        return new RecipeEmbeddingSource(
                recipeId,
                title,
                "Món chính",
                "Việt Nam",
                false,
                true,
                true,
                40,
                List.of("Thịt bò", "Bánh phở"));
    }

    @Test
    @DisplayName("Listener methods run asynchronously on AI_TASK_EXECUTOR after transaction commit")
    void listenerMethodsCarryAsyncAndAfterCommitAnnotations() throws Exception {
        for (Method method : List.of(
                RecipeEmbeddingEventListener.class.getMethod("onRecipePublished", RecipePublishedEvent.class),
                RecipeEmbeddingEventListener.class.getMethod(
                        "onRecipeRevisionApproved", RecipeRevisionApprovedEvent.class),
                RecipeEmbeddingEventListener.class.getMethod("onRecipeArchived", RecipeArchivedEvent.class))) {
            Async async = method.getAnnotation(Async.class);
            TransactionalEventListener txEvent = method.getAnnotation(TransactionalEventListener.class);
            assertThat(async).as(method.getName() + " @Async").isNotNull();
            assertThat(async.value()).isEqualTo(AiAsyncConfig.AI_TASK_EXECUTOR);
            assertThat(txEvent).as(method.getName() + " @TransactionalEventListener").isNotNull();
            assertThat(txEvent.phase()).isEqualTo(TransactionPhase.AFTER_COMMIT);
        }
    }

    @Test
    @DisplayName("RecipePublishedEvent embeds and upserts newly published recipe")
    void onRecipePublishedEmbedsAndUpserts() {
        RecipeEmbeddingSource source = sampleSource(105L, "Phở bò tái");
        EmbeddingText expected = textBuilder.build(source);
        float[] vector = new float[] {0.25f, 0.75f};

        when(embeddings.findPublishedById(105L)).thenReturn(Optional.of(new PublishedRecipe(source, null, null)));
        when(client.model()).thenReturn("gemini-embedding-001");
        when(client.embed(expected.text(), EmbeddingTask.RETRIEVAL_DOCUMENT)).thenReturn(vector);

        listener.onRecipePublished(new RecipePublishedEvent(105L));

        verify(embeddings).upsert(105L, vector, "gemini-embedding-001", expected.contentHash());
    }

    @Test
    @DisplayName("RecipeRevisionApprovedEvent skips provider call when content hash and model are unchanged")
    void onRecipeRevisionApprovedSkipsWhenHashAndModelMatch() {
        RecipeEmbeddingSource source = sampleSource(105L, "Phở bò tái");
        EmbeddingText expected = textBuilder.build(source);

        when(embeddings.findPublishedById(105L))
                .thenReturn(Optional.of(new PublishedRecipe(source, expected.contentHash(), "gemini-embedding-001")));
        when(client.model()).thenReturn("gemini-embedding-001");

        listener.onRecipeRevisionApproved(new RecipeRevisionApprovedEvent(105L, false));

        verify(client, never()).embed(anyString(), any());
        verify(embeddings, never()).upsert(anyLong(), any(), anyString(), anyString());
    }

    @Test
    @DisplayName("RecipeRevisionApprovedEvent re-embeds when content hash changed")
    void onRecipeRevisionApprovedReembedsOnChangedHash() {
        RecipeEmbeddingSource source = sampleSource(105L, "Phở bò tái nạm");
        EmbeddingText expected = textBuilder.build(source);
        float[] vector = new float[] {0.5f, 0.5f};

        when(embeddings.findPublishedById(105L))
                .thenReturn(Optional.of(new PublishedRecipe(source, "stale-hash", "gemini-embedding-001")));
        when(client.model()).thenReturn("gemini-embedding-001");
        when(client.embed(expected.text(), EmbeddingTask.RETRIEVAL_DOCUMENT)).thenReturn(vector);

        listener.onRecipeRevisionApproved(new RecipeRevisionApprovedEvent(105L, true));

        verify(embeddings).upsert(105L, vector, "gemini-embedding-001", expected.contentHash());
    }

    @Test
    @DisplayName("RecipeArchivedEvent deletes stored embedding row")
    void onRecipeArchivedDeletesEmbedding() {
        listener.onRecipeArchived(new RecipeArchivedEvent(105L));

        verify(embeddings).deleteByRecipeId(105L);
    }

    @Test
    @DisplayName("FR-018 / Edge Case 9: AiUnavailableException and RuntimeException are isolated without propagating")
    void providerAndRuntimeExceptionsAreIsolated() {
        RecipeEmbeddingSource source = sampleSource(105L, "Bún bò Huế");
        when(embeddings.findPublishedById(105L)).thenReturn(Optional.of(new PublishedRecipe(source, null, null)));
        when(client.model()).thenReturn("gemini-embedding-001");
        when(client.embed(anyString(), eq(EmbeddingTask.RETRIEVAL_DOCUMENT)))
                .thenThrow(new AiUnavailableException("Gemini HTTP 503"));

        assertThatCode(() -> listener.onRecipePublished(new RecipePublishedEvent(105L)))
                .doesNotThrowAnyException();
        verify(embeddings, never()).upsert(anyLong(), any(), anyString(), anyString());

        doThrow(new IllegalStateException("Transient DB glitch")).when(embeddings).deleteByRecipeId(999L);
        assertThatCode(() -> listener.onRecipeArchived(new RecipeArchivedEvent(999L)))
                .doesNotThrowAnyException();
    }
}
