package com.dom.sprout.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import lombok.Data;

/**
 * Represents an item available in the shop, including its name, price, associated image, item type
 * and assigned tags.
 */
@Entity
@Table(name = "item")
@Data
public class Item {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id")
  private Long id;

  @Column(name = "name", nullable = false)
  private String name;

  @Column(name = "price", nullable = false)
  private BigDecimal price;

  @Column(name = "imgName")
  private String imgName;

  @Enumerated(EnumType.STRING)
  private ItemType itemType;

  @ManyToMany
  @JoinTable(
      name = "item_tags",
      joinColumns = @JoinColumn(name = "item_id", nullable = false),
      inverseJoinColumns = @JoinColumn(name = "tag_id", nullable = false),
      uniqueConstraints = @UniqueConstraint(columnNames = {"item_id", "tag_id"}))
  private Set<Tag> tags = new HashSet<>();
}
