package com.uniblog.like;

import com.uniblog.post.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface LikeRepository extends JpaRepository<Like, LikeId> {

    boolean existsByPostIdAndUserId(UUID postId, UUID userId);

    @Query("SELECT CASE WHEN COUNT(l) > 0 THEN true ELSE false END FROM Like l WHERE l.user.id = :userId AND l.post.id = :postId")
    boolean existsByUserIdAndPostId(@Param("userId") UUID userId, @Param("postId") UUID postId);

    @Query("SELECT COUNT(l) FROM Like l WHERE l.post.id = :postId")
    long countByPostId(@Param("postId") UUID postId);

    void deleteByUserIdAndPostId(@Param("userId") UUID userId, @Param("postId") UUID postId);

    long count();
}
