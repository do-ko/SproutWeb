package com.dom.sprout.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.util.HashSet;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a tag that can be associated with multiple shop items to describe their
 * characteristics.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "tags")
public class Tag {

  @Id @GeneratedValue private Long id;

  @Column(unique = true)
  private String tagName;

  @JsonIgnore
  @ManyToMany(mappedBy = "tags")
  private Set<Item> items = new HashSet<>();

  public Tag(String tagName) {
    this.tagName = tagName;
  }

  @Override
  public String toString() {
    return "Tag{" + "id=" + id + ", tagName='" + tagName + '\'' + '}';
  }
}
