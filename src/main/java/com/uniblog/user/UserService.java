package com.uniblog.user;

import com.uniblog.common.exception.BadRequestException;
import com.uniblog.common.exception.ResourceNotFoundException;
import com.uniblog.post.PostRepository;
import com.uniblog.user.dto.UserProfileRequest;
import com.uniblog.user.dto.UserProfileResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final PostRepository postRepository;

    public User getUserById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
    }

    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getUserProfile(UUID id) {
        User user = getUserById(id);
        long postsCount = postRepository.countByAuthorId(id);
        long subscribersCount = subscriptionRepository.countByAuthorId(id);
        return UserProfileResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .username(user.getUsername())
                .role(user.getRole())
                .avatarUrl(user.getAvatarUrl())
                .isVerified(user.getIsVerified())
                .createdAt(user.getCreatedAt())
                .postsCount(postsCount)
                .subscribersCount(subscribersCount)
                .build();
    }

    @Transactional
    public UserProfileResponse updateProfile(String username, UserProfileRequest request) {
        User currentUser = getCurrentUser(username);

        if (request.getUsername() != null && !request.getUsername().equals(currentUser.getUsername())) {
            if (userRepository.existsByUsername(request.getUsername())) {
                throw new BadRequestException("Username already taken");
            }
            currentUser.setUsername(request.getUsername());
        }

        if (request.getAvatarUrl() != null) {
            currentUser.setAvatarUrl(request.getAvatarUrl());
        }

        User updatedUser = userRepository.save(currentUser);
        long postsCount = postRepository.countByAuthorId(updatedUser.getId());
        long subscribersCount = subscriptionRepository.countByAuthorId(updatedUser.getId());
        return UserProfileResponse.builder()
                .id(updatedUser.getId())
                .email(updatedUser.getEmail())
                .username(updatedUser.getUsername())
                .role(updatedUser.getRole())
                .avatarUrl(updatedUser.getAvatarUrl())
                .isVerified(updatedUser.getIsVerified())
                .createdAt(updatedUser.getCreatedAt())
                .postsCount(postsCount)
                .subscribersCount(subscribersCount)
                .build();
    }

    public User getCurrentUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
    }
}
