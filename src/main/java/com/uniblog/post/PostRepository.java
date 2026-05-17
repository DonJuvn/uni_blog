package com.uniblog.post;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PostRepository extends JpaRepository<Post, UUID> {

    Page<Post> findByStatus(PostStatus status, Pageable pageable);

    Page<Post> findByAuthorId(UUID authorId, Pageable pageable);

    Page<Post> findByCategoryId(UUID categoryId, Pageable pageable);

    Optional<Post> findBySlug(String slug);

    @Query(value = "SELECT * FROM posts WHERE status='PUBLISHED' AND " +
            "search_vector @@ to_tsquery('english', :query) " +
            "ORDER BY ts_rank(search_vector, to_tsquery('english', :query)) DESC",
            nativeQuery = true)
    Page<Post> searchPosts(@Param("query") String query, Pageable pageable);

    @Query("SELECT p FROM Post p WHERE p.author.id IN :authorIds ORDER BY p.publishedAt DESC")
    Page<Post> findPostsByAuthorIds(@Param("authorIds") Collection<UUID> authorIds, Pageable pageable);

    @Modifying
    @Query("UPDATE Post p SET p.viewsCount = p.viewsCount + 1 WHERE p.id = :id")
    void incrementViews(@Param("id") UUID id);

    long countByAuthorId(UUID authorId);
}
