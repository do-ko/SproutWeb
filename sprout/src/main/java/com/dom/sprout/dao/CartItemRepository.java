package com.dom.sprout.dao;

import com.dom.sprout.entity.CartItem;
import com.dom.sprout.entity.CartItemId;
import com.dom.sprout.entity.user.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** JPA repository for cart items. */
@Repository
public interface CartItemRepository extends JpaRepository<CartItem, CartItemId> {
  List<CartItem> findByUser(User user);

  void deleteCartItemByUser(User user);
}
