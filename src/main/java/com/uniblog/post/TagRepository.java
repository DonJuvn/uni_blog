package com.uniblog.post;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TagRepository extends JpaRepository<Tag, UUID> {

    Optional<Tag> findBySlug(@Param("slug") String slug);

    Optional<Tag> findByName(@Param("name") String name);

    boolean existsByName(String name);

    boolean existsBySlug(String slug);
}
