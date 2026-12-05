package com.wikicook.recipe.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.wikicook.recipe.repository.IngredientCatalogRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** A typed new ingredient name becomes a catalogue row (research R6, AS 1.4, edge "matches an existing name"). */
@ExtendWith(MockitoExtension.class)
class ProposedIngredientServiceTest {

    static final long AUTHOR = 7;

    @Mock
    IngredientCatalogRepository catalog;

    @InjectMocks
    ProposedIngredientService service;

    @Test
    void nameMatchingAnApprovedIngredientUsesIt() {
        when(catalog.findApprovedByName("Hanh La")).thenReturn(Optional.of(42L));

        assertThat(service.resolve("Hanh La", AUTHOR)).isEqualTo(42L);
        verify(catalog, never()).insertProposed(anyString(), anyLong());
    }

    @Test
    void authorsExistingProposalIsReused() {
        when(catalog.findApprovedByName("Bạc hà")).thenReturn(Optional.empty());
        when(catalog.findProposedByName("Bạc hà", AUTHOR)).thenReturn(Optional.of(77L));

        assertThat(service.resolve("Bạc hà", AUTHOR)).isEqualTo(77L);
        verify(catalog, never()).insertProposed(anyString(), anyLong());
    }

    @Test
    void otherwiseANewProposedRowIsCreated() {
        when(catalog.findApprovedByName("Bạc hà (dọc mùng)")).thenReturn(Optional.empty());
        when(catalog.findProposedByName("Bạc hà (dọc mùng)", AUTHOR)).thenReturn(Optional.empty());
        when(catalog.insertProposed("Bạc hà (dọc mùng)", AUTHOR)).thenReturn(99L);

        assertThat(service.resolve("  Bạc hà (dọc mùng) ", AUTHOR)).isEqualTo(99L);
    }

    @Test
    void findExistingNeverCreates() {
        when(catalog.findApprovedByName("Lá lốt")).thenReturn(Optional.empty());
        when(catalog.findProposedByName("Lá lốt", AUTHOR)).thenReturn(Optional.empty());

        assertThat(service.findExisting("Lá lốt", AUTHOR)).isEmpty();
        verify(catalog, never()).insertProposed(anyString(), anyLong());
    }

    @Test
    void findExistingReturnsApprovedThenProposed() {
        when(catalog.findApprovedByName("Muối")).thenReturn(Optional.of(5L));
        assertThat(service.findExisting("Muối", AUTHOR)).contains(5L);

        when(catalog.findApprovedByName("Lá é")).thenReturn(Optional.empty());
        when(catalog.findProposedByName("Lá é", AUTHOR)).thenReturn(Optional.of(6L));
        assertThat(service.findExisting("Lá é", AUTHOR)).contains(6L);
    }
}
