package com.dom.sprout.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.dom.sprout.dao.CartItemRepository;
import com.dom.sprout.dao.ItemRepository;
import com.dom.sprout.dao.UserRepository;
import com.dom.sprout.dto.CartResponse;
import com.dom.sprout.entity.CartItem;
import com.dom.sprout.entity.CartItemId;
import com.dom.sprout.entity.Item;
import com.dom.sprout.entity.user.User;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Unit tests for shopping cart service operations using mocked dependencies. */
@ExtendWith(MockitoExtension.class)
public class CartServiceTest {

  private static final String EMAIL = "test@example.com";
  private static final Long USER_ID = 1L;
  private static final Long ITEM_ID = 10L;

  @Mock private UserRepository userRepository;

  @Mock private CartItemRepository cartItemRepository;

  @Mock private ItemRepository itemRepository;

  @InjectMocks private CartServiceImpl cartService;

  private User user;
  private Item item;

  @BeforeEach
  void setUp() {
    user = new User();
    user.setId(USER_ID);
    user.setEmail(EMAIL);

    item = new Item();
    item.setId(ITEM_ID);
  }

  private CartItem createCartItem(int count) {
    CartItem cartItem = new CartItem();
    cartItem.setUser(user);
    cartItem.setItem(item);
    cartItem.setCount(count);
    return cartItem;
  }

  @Test
  void shouldReturnCartWithCorrectTotal() {
    // Arrange
    CartItem firstItem = createCartItem(2);
    CartItem secondItem = createCartItem(3);

    when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

    when(cartItemRepository.findByUser(user)).thenReturn(List.of(firstItem, secondItem));

    // Act
    CartResponse response = cartService.getCart(EMAIL);

    // Assert
    assertThat(response.getTotal()).isEqualTo(5);
    assertThat(response.getItems()).containsExactly(firstItem, secondItem);

    verify(cartItemRepository).findByUser(user);
  }

  @Test
  void shouldReturnEmptyCart() {
    when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

    when(cartItemRepository.findByUser(user)).thenReturn(List.of());

    CartResponse response = cartService.getCart(EMAIL);

    assertThat(response.getTotal()).isZero();
    assertThat(response.getItems()).isEmpty();
  }

  @Test
  void shouldThrowExceptionWhenGettingCartForUnknownUser() {
    when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> cartService.getCart(EMAIL)).isInstanceOf(NoSuchElementException.class);

    verifyNoInteractions(cartItemRepository, itemRepository);
  }

  @Test
  void shouldAddNewItemToCart() {
    CartItem savedItem = createCartItem(1);

    when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

    when(itemRepository.findById(ITEM_ID)).thenReturn(Optional.of(item));

    when(cartItemRepository.findById(any(CartItemId.class))).thenReturn(Optional.empty());

    when(cartItemRepository.findByUser(user)).thenReturn(List.of(savedItem));

    CartResponse response = cartService.addItemToCart(EMAIL, ITEM_ID);

    ArgumentCaptor<CartItem> captor = ArgumentCaptor.forClass(CartItem.class);

    verify(cartItemRepository).save(captor.capture());

    CartItem capturedItem = captor.getValue();

    assertThat(capturedItem.getUser()).isEqualTo(user);
    assertThat(capturedItem.getItem()).isEqualTo(item);
    assertThat(capturedItem.getCount()).isEqualTo(1);

    assertThat(response.getTotal()).isEqualTo(1);
    assertThat(response.getItems()).containsExactly(savedItem);
  }

  @Test
  void shouldIncrementCountOfExistingItem() {
    CartItem cartItem = createCartItem(2);

    when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

    when(itemRepository.findById(ITEM_ID)).thenReturn(Optional.of(item));

    when(cartItemRepository.findById(any(CartItemId.class))).thenReturn(Optional.of(cartItem));

    when(cartItemRepository.findByUser(user)).thenReturn(List.of(cartItem));

    CartResponse response = cartService.addItemToCart(EMAIL, ITEM_ID);

    assertThat(cartItem.getCount()).isEqualTo(3);
    assertThat(response.getTotal()).isEqualTo(3);
    assertThat(response.getItems()).containsExactly(cartItem);

    verify(cartItemRepository).save(cartItem);
    verify(cartItemRepository, never()).delete(any(CartItem.class));
  }

  @Test
  void shouldThrowExceptionWhenAddingUnknownItem() {
    when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

    when(itemRepository.findById(ITEM_ID)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> cartService.addItemToCart(EMAIL, ITEM_ID))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("Item with id: " + ITEM_ID + " not found");

    verifyNoInteractions(cartItemRepository);
  }

  @Test
  void shouldThrowExceptionWhenAddingItemForUnknownUser() {
    when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> cartService.addItemToCart(EMAIL, ITEM_ID))
        .isInstanceOf(NoSuchElementException.class);

    verifyNoInteractions(itemRepository, cartItemRepository);
  }

  @Test
  void shouldDecrementItemCount() {
    CartItem cartItem = createCartItem(3);

    when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

    when(itemRepository.findById(ITEM_ID)).thenReturn(Optional.of(item));

    when(cartItemRepository.findById(any(CartItemId.class))).thenReturn(Optional.of(cartItem));

    when(cartItemRepository.findByUser(user)).thenReturn(List.of(cartItem));

    CartResponse response = cartService.removeItemFromCart(EMAIL, ITEM_ID);

    assertThat(cartItem.getCount()).isEqualTo(2);
    assertThat(response.getTotal()).isEqualTo(2);
    assertThat(response.getItems()).containsExactly(cartItem);

    verify(cartItemRepository).save(cartItem);
    verify(cartItemRepository, never()).delete(any(CartItem.class));
  }

  @Test
  void shouldDeleteCartItemWhenCountIsOne() {
    CartItem cartItem = createCartItem(1);

    when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

    when(itemRepository.findById(ITEM_ID)).thenReturn(Optional.of(item));

    when(cartItemRepository.findById(any(CartItemId.class))).thenReturn(Optional.of(cartItem));

    when(cartItemRepository.findByUser(user)).thenReturn(List.of());

    CartResponse response = cartService.removeItemFromCart(EMAIL, ITEM_ID);

    assertThat(response.getTotal()).isZero();
    assertThat(response.getItems()).isEmpty();

    verify(cartItemRepository).delete(cartItem);
    verify(cartItemRepository, never()).save(any(CartItem.class));
  }

  @Test
  void shouldLeaveCartUnchangedWhenItemIsNotInCart() {
    CartItem existingItem = createCartItem(4);

    when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

    when(itemRepository.findById(ITEM_ID)).thenReturn(Optional.of(item));

    when(cartItemRepository.findById(any(CartItemId.class))).thenReturn(Optional.empty());

    when(cartItemRepository.findByUser(user)).thenReturn(List.of(existingItem));

    CartResponse response = cartService.removeItemFromCart(EMAIL, ITEM_ID);

    assertThat(response.getTotal()).isEqualTo(4);
    assertThat(response.getItems()).containsExactly(existingItem);

    verify(cartItemRepository, never()).save(any(CartItem.class));
    verify(cartItemRepository, never()).delete(any(CartItem.class));
  }

  @Test
  void shouldThrowExceptionWhenRemovingUnknownItem() {
    when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

    when(itemRepository.findById(ITEM_ID)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> cartService.removeItemFromCart(EMAIL, ITEM_ID))
        .isInstanceOf(NoSuchElementException.class)
        .hasMessage("Item with id: " + ITEM_ID + " not found");

    verifyNoInteractions(cartItemRepository);
  }

  @Test
  void shouldThrowExceptionWhenRemovingItemForUnknownUser() {
    when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> cartService.removeItemFromCart(EMAIL, ITEM_ID))
        .isInstanceOf(NoSuchElementException.class);

    verifyNoInteractions(itemRepository, cartItemRepository);
  }

  @Test
  void shouldClearCart() {
    when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

    cartService.clearCart(EMAIL);

    verify(cartItemRepository).deleteCartItemByUser(user);
    verifyNoInteractions(itemRepository);
  }

  @Test
  void shouldThrowExceptionWhenClearingCartForUnknownUser() {
    when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> cartService.clearCart(EMAIL))
        .isInstanceOf(NoSuchElementException.class);

    verifyNoInteractions(cartItemRepository, itemRepository);
  }
}
