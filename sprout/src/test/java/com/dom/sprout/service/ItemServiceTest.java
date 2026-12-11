package com.dom.sprout.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.dom.sprout.dao.ItemRepository;
import com.dom.sprout.dto.CreateItemRequest;
import com.dom.sprout.dto.EditItemRequest;
import com.dom.sprout.entity.Item;
import com.dom.sprout.entity.ItemType;
import com.dom.sprout.entity.Tag;
import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Unit tests for item service operations using mocked dependencies. */
@ExtendWith(MockitoExtension.class)
public class ItemServiceTest {
  private static final Long ITEM_ID = 1L;
  private static final Long TAG_ID = 10L;
  private static final String ITEM_NAME = "Test item";

  @Mock private ItemRepository itemRepository;

  @Mock private TagService tagService;

  @InjectMocks private ItemServiceImpl itemService;

  private Item item;

  @BeforeEach
  void setUp() {
    item = new Item();
    item.setId(ITEM_ID);
    item.setName(ITEM_NAME);
  }

  @Test
  void shouldReturnAllItems() {
    Item secondItem = new Item();
    secondItem.setId(2L);
    secondItem.setName("Second item");

    when(itemRepository.findAll()).thenReturn(List.of(item, secondItem));

    List<Item> result = itemService.findAll();

    assertThat(result).containsExactly(item, secondItem);

    verify(itemRepository).findAll();
  }

  @Test
  void shouldReturnEmptyListWhenNoItemsExist() {
    when(itemRepository.findAll()).thenReturn(List.of());

    List<Item> result = itemService.findAll();

    assertThat(result).isEmpty();
  }

  @Test
  void shouldFindItemById() {
    when(itemRepository.findById(ITEM_ID)).thenReturn(Optional.of(item));

    Item result = itemService.findById(ITEM_ID);

    assertThat(result).isSameAs(item);

    verify(itemRepository).findById(ITEM_ID);
  }

  @Test
  void shouldThrowExceptionWhenItemNotFound() {
    when(itemRepository.findById(ITEM_ID)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> itemService.findById(ITEM_ID))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("Item with id: " + ITEM_ID + " not found.");
  }

  @Test
  void shouldAddNewItem() {
    CreateItemRequest request =
        CreateItemRequest.builder()
            .name(ITEM_NAME)
            .price(new BigDecimal("19.99"))
            .itemType(ItemType.values()[0])
            .build();

    when(itemRepository.save(any(Item.class)))
        .thenAnswer(invocation -> {
          Item savedItem = invocation.getArgument(0);

          if (savedItem.getId() == null) {
            savedItem.setId(ITEM_ID);
          }

          return savedItem;
        });

    Item result = itemService.addNewItem(request);

    assertThat(result.getId()).isEqualTo(ITEM_ID);
    assertThat(result.getName()).isEqualTo(request.getName());
    assertThat(result.getPrice()).isEqualTo(request.getPrice());
    assertThat(result.getItemType()).isEqualTo(request.getItemType());
    assertThat(result.getImgName()).isEqualTo("item_" + ITEM_ID);

    verify(itemRepository, times(2)).save(any(Item.class));
  }

  @Test
  void shouldEditExistingItem() {
    EditItemRequest request =
        EditItemRequest.builder()
            .id(ITEM_ID)
            .name("Updated item")
            .price(new BigDecimal("29.99"))
            .build();

    when(itemRepository.findById(ITEM_ID)).thenReturn(Optional.of(item));

    when(itemRepository.save(any(Item.class))).thenAnswer(invocation -> invocation.getArgument(0));

    Item result = itemService.editItem(request);

    assertThat(result.getId()).isEqualTo(ITEM_ID);
    assertThat(result.getName()).isEqualTo("Updated item");
    assertThat(result.getPrice()).isEqualTo(new BigDecimal("29.99"));

    verify(itemRepository).save(item);
  }

  @Test
  void shouldPreserveOtherPropertiesWhenEditingItem() {
    item.setImgName("item_1");
    item.setItemType(ItemType.values()[0]);

    EditItemRequest request =
        EditItemRequest.builder()
            .id(ITEM_ID)
            .name("Updated item")
            .price(new BigDecimal("29.99"))
            .build();

    when(itemRepository.findById(ITEM_ID)).thenReturn(Optional.of(item));

    when(itemRepository.save(item)).thenReturn(item);

    Item result = itemService.editItem(request);

    assertThat(result.getImgName()).isEqualTo("item_1");
    assertThat(result.getItemType()).isEqualTo(ItemType.values()[0]);
  }

  @Test
  void shouldThrowExceptionWhenEditingUnknownItem() {
    EditItemRequest request = EditItemRequest.builder().id(ITEM_ID).build();

    when(itemRepository.findById(ITEM_ID)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> itemService.editItem(request))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("Item with id: " + ITEM_ID + " not found.");

    verify(itemRepository, never()).save(any(Item.class));
  }

  @Test
  void shouldDeleteItemById() {
    itemService.deleteById(ITEM_ID);

    verify(itemRepository).deleteById(ITEM_ID);
  }

  @Test
  void shouldAddTagToItem() {
    Tag tag = new Tag();
    tag.setId(TAG_ID);

    when(itemRepository.findById(ITEM_ID)).thenReturn(Optional.of(item));

    when(tagService.findById(TAG_ID)).thenReturn(tag);

    when(itemRepository.save(item)).thenReturn(item);

    Item result = itemService.addTagToItem(ITEM_ID, TAG_ID);

    assertThat(result.getTags()).contains(tag);

    verify(tagService).findById(TAG_ID);
    verify(itemRepository).save(item);
  }

  @Test
  void shouldThrowExceptionWhenAddingTagToUnknownItem() {
    when(itemRepository.findById(ITEM_ID)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> itemService.addTagToItem(ITEM_ID, TAG_ID))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("Item with id: " + ITEM_ID + " not found.");

    verifyNoInteractions(tagService);
    verify(itemRepository, never()).save(any(Item.class));
  }

  @Test
  void shouldThrowExceptionWhenTagNotFound() {
    when(itemRepository.findById(ITEM_ID)).thenReturn(Optional.of(item));

    when(tagService.findById(TAG_ID)).thenThrow(new NoSuchElementException("Tag not found"));

    assertThatThrownBy(() -> itemService.addTagToItem(ITEM_ID, TAG_ID))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("Tag not found");

    assertThat(item.getTags()).isEmpty();

    verify(itemRepository, never()).save(any(Item.class));
  }

  @Test
  void shouldNotDuplicateExistingTag() {
    Tag tag = new Tag();
    tag.setId(TAG_ID);

    item.getTags().add(tag);

    when(itemRepository.findById(ITEM_ID)).thenReturn(Optional.of(item));

    when(tagService.findById(TAG_ID)).thenReturn(tag);

    when(itemRepository.save(item)).thenReturn(item);

    Item result = itemService.addTagToItem(ITEM_ID, TAG_ID);

    assertThat(result.getTags()).containsExactly(tag);
  }
}
