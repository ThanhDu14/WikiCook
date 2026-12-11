package com.wikicook.shoppinglist.service;

import com.wikicook.shoppinglist.domain.*;
import com.wikicook.shoppinglist.repository.ShoppingListItemRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import java.util.UUID;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShoppingListCheckedServiceTest {
    @Mock ShoppingListItemRepository items;
    @InjectMocks ShoppingListService service;
    private ShoppingListItem item(long owner) {
        ShoppingList list = new ShoppingList(owner, "Groceries"); list.setId(42L);
        return new ShoppingListItem(list, UUID.randomUUID(), null, "Salt", null, null, null, 6L);
    }
    @Test void savesCheckUncheckAndRetryAsExplicitValues() {
        ShoppingListItem item = item(100L);
        when(items.findByClientUuid(item.getClientUuid())).thenReturn(Optional.of(item));
        when(items.saveAndFlush(item)).thenReturn(item);
        assertThat(service.updateItemChecked(100L, item.getClientUuid(), true).isChecked()).isTrue();
        assertThat(service.updateItemChecked(100L, item.getClientUuid(), true).isChecked()).isTrue();
        assertThat(service.updateItemChecked(100L, item.getClientUuid(), false).isChecked()).isFalse();
        verify(items, times(3)).saveAndFlush(item);
    }
    @Test void rejectsAnotherOwnersItemWithoutWriting() {
        ShoppingListItem item = item(200L);
        when(items.findByClientUuid(item.getClientUuid())).thenReturn(Optional.of(item));
        assertThatThrownBy(() -> service.updateItemChecked(100L, item.getClientUuid(), true)).isInstanceOf(ShoppingListNotFoundException.class);
        assertThat(item.isChecked()).isFalse(); verify(items, never()).saveAndFlush(any());
    }
    @Test void rejectsArchivedAndClearedItems() {
        ShoppingListItem item = item(100L);
        when(items.findByClientUuid(item.getClientUuid())).thenReturn(Optional.of(item));
        item.getShoppingList().setStatus(ShoppingListStatus.ARCHIVED);
        assertThatThrownBy(() -> service.updateItemChecked(100L, item.getClientUuid(), true)).isInstanceOf(ShoppingListNotFoundException.class);
        item.getShoppingList().setStatus(ShoppingListStatus.ACTIVE); item.setCleared(true);
        assertThatThrownBy(() -> service.updateItemChecked(100L, item.getClientUuid(), true)).isInstanceOf(ShoppingListNotFoundException.class);
        verify(items, never()).saveAndFlush(any());
    }
    @Test void rejectsMissingItem() {
        UUID uuid = UUID.randomUUID(); when(items.findByClientUuid(uuid)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.updateItemChecked(100L, uuid, true)).isInstanceOf(ShoppingListNotFoundException.class);
        verify(items, never()).saveAndFlush(any());
    }
}
