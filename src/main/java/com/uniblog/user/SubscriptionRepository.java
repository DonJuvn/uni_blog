package com.uniblog.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, SubscriptionId> {

    boolean existsByFollowerIdAndAuthorId(UUID followerId, UUID authorId);

    @Modifying
    @Query("DELETE FROM Subscription s WHERE s.follower.id = :followerId AND s.author.id = :authorId")
    void deleteByFollowerIdAndAuthorId(@Param("followerId") UUID followerId, @Param("authorId") UUID authorId);

    @Query("SELECT s FROM Subscription s WHERE s.follower.id = :followerId")
    List<Subscription> findByFollowerId(@Param("followerId") UUID followerId);

    @Query("SELECT s FROM Subscription s WHERE s.author.id = :authorId")
    List<Subscription> findByAuthorId(@Param("authorId") UUID authorId);

    long countByAuthorId(UUID authorId);

    long countByFollowerId(UUID followerId);
}
