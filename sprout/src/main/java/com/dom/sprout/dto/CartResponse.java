package com.dom.sprout.dto;

import com.dom.sprout.entity.CartItem;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Represents a shopping cart response containing the cart total and its associated items. */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CartResponse {
  private int total;
  private List<CartItem> items;
}
