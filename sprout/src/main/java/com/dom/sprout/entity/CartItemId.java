package com.dom.sprout.entity;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents the composite primary key of a shopping cart item, consisting of the user and item
 * identifiers.
 */
@Embeddable
@AllArgsConstructor
@NoArgsConstructor
@Data
public class CartItemId implements Serializable {
  private Long userId;
  private Long itemId;
}
