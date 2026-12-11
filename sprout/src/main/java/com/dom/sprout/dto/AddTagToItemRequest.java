package com.dom.sprout.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a request to associate an existing tag with an existing item.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AddTagToItemRequest {
  private Long tagId;
  private Long itemId;
}
