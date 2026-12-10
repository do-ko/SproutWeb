package com.dom.sprout.dao;

import com.dom.sprout.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** JPA repository for shop item's tags. */
@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {}
