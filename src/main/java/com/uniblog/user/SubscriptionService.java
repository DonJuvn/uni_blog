package com.uniblog.user;

import com.uniblog.common.exception.BadRequestException;
import com.uniblog.common.exception.ResourceNotFoundException;
import com.uniblog.post.PostRepository;
import com.uniblog.post.dto.PostResponse;
import com.uniblog.user.dto.SubscriptionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final UserRepository userRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final PostRepository postRepository;

    @Transactional
    public boolean toggleSubscription(UUID authorId, String username) {
        User follower = getUserByUsername(username);
        User author = getUserById(authorId);

        if (follower.getId().equals(author.getId())) {
            throw new BadRequestException("You cannot subscribe to yourself");
        }

        boolean exists = subscriptionRepository.existsByFollowerIdAndAuthorId(follower.getId(), author.getId());

        if (exists) {
            subscriptionRepository.deleteByFollowerIdAndAuthorId(follower.getId(), author.getId());
            return false;
        } else {
            Subscription subscription = Subscription.builder()
                    .follower(follower)
                    .author(author)
                    .build();
            subscriptionRepository.save(subscription);
            return true;
        }
    }

    @Transactional(readOnly = true)
    public List<SubscriptionResponse> getSubscribers(UUID userId) {
        List<Subscription> subscriptions = subscriptionRepository.findByAuthorId(userId);
        return subscriptions.stream()
                .map(s -> SubscriptionResponse.builder()
                        .userId(s.getFollower().getId())
                        .username(s.getFollower().getUsername())
                        .avatarUrl(s.getFollower().getAvatarUrl())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SubscriptionResponse> getFollowing(UUID userId) {
        List<Subscription> subscriptions = subscriptionRepository.findByFollowerId(userId);
        return subscriptions.stream()
                .map(s -> SubscriptionResponse.builder()
                        .userId(s.getAuthor().getId())
                        .username(s.getAuthor().getUsername())
                        .avatarUrl(s.getAuthor().getAvatarUrl())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<UUID> getFeed(UUID userId, int page, int size) {
        List<Subscription> subscriptions = subscriptionRepository.findByFollowerId(userId);
        List<UUID> authorIds = subscriptions.stream()
                .map(s -> s.getAuthor().getId())
                .collect(Collectors.toList());

        if (authorIds.isEmpty()) {
            return Page.empty();
        }

        Pageable pageable = PageRequest.of(page, size);
        return postRepository.findPostsByAuthorIds(authorIds, pageable)
                .map(post -> post.getId());
    }

    @Transactional(readOnly = true)
    public Page<UUID> getFeedByUsername(String username, int page, int size) {
        User user = getUserByUsername(username);
        return getFeed(user.getId(), page, size);
    }

    private User getUserById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
    }

    private User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
    }
}
