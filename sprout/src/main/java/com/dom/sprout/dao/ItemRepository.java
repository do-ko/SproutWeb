package com.dom.sprout.dao;

import com.dom.sprout.entity.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** JPA repository for shop items. */
@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {}
