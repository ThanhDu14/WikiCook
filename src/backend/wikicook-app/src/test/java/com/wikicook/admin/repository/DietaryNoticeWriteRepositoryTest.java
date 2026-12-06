package com.wikicook.admin.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

@ExtendWith(MockitoExtension.class)
class DietaryNoticeWriteRepositoryTest {

    @Mock
    private NamedParameterJdbcTemplate jdbc;

    @Test
    @DisplayName("Truncates subject and replacement names to 100 chars and inserts INGREDIENT_MERGED notices")
    void notifyIngredientMergedTruncatesNamesAndExecutesInsert() {
        DietaryNoticeWriteRepository repo = new DietaryNoticeWriteRepository(jdbc);
        when(jdbc.update(anyString(), any(MapSqlParameterSource.class))).thenReturn(2);

        String longSubject = "S".repeat(120);
        String longReplacement = "R".repeat(120);

        int count = repo.notifyUsersOfMergedIngredient(45L, longSubject, longReplacement);

        assertThat(count).isEqualTo(2);
        ArgumentCaptor<MapSqlParameterSource> captor = ArgumentCaptor.forClass(MapSqlParameterSource.class);
        verify(jdbc).update(anyString(), captor.capture());
        MapSqlParameterSource params = captor.getValue();
        assertThat(params.getValue("ingredientId")).isEqualTo(45L);
        assertThat((String) params.getValue("subjectName")).hasSize(100);
        assertThat((String) params.getValue("replacementName")).hasSize(100);
    }

    @Test
    @DisplayName("Inserts INGREDIENT_REMOVED and ALLERGEN_REMOVED notices for affected users")
    void notifyRemovedIngredientAndAllergen() {
        DietaryNoticeWriteRepository repo = new DietaryNoticeWriteRepository(jdbc);
        when(jdbc.update(anyString(), any(MapSqlParameterSource.class))).thenReturn(1);

        assertThat(repo.notifyUsersOfRemovedIngredient(12L, "Hành tây")).isEqualTo(1);
        assertThat(repo.notifyUsersOfRemovedAllergenFromIngredient(3L, "Đậu phộng")).isEqualTo(1);
    }
}
