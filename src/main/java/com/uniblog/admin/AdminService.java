package com.uniblog.admin;

import com.uniblog.admin.dto.AdminUserResponse;
import com.uniblog.admin.dto.StatsResponse;
import com.uniblog.comment.Comment;
import com.uniblog.comment.CommentRepository;
import com.uniblog.common.exception.ResourceNotFoundException;
import com.uniblog.like.LikeRepository;
import com.uniblog.post.Post;
import com.uniblog.post.PostRepository;
import com.uniblog.post.PostStatus;
import com.uniblog.user.Role;
import com.uniblog.user.User;
import com.uniblog.user.UserRepository;
import com.uniblog.user.SubscriptionRepository;
import com.opencsv.CSVWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.StringWriter;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final LikeRepository likeRepository;
    private final SubscriptionRepository subscriptionRepository;

    @Transactional(readOnly = true)
    public Page<AdminUserResponse> getAllUsers(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return userRepository.findAll(pageable)
                .map(this::mapToAdminUserResponse);
    }

    @Transactional
    public void changeUserRole(UUID userId, Role newRole) {
        User user = getUserById(userId);
        user.setRole(newRole);
        userRepository.save(user);
    }

    @Transactional
    public void toggleBan(UUID userId) {
        User user = getUserById(userId);
        user.setIsBanned(!user.getIsBanned());
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public StatsResponse getStats() {
        long totalUsers = userRepository.count();
        long totalPosts = postRepository.count();
        long totalComments = commentRepository.count();
        long totalLikes = likeRepository.count();
        long publishedPosts = postRepository.findByStatus(PostStatus.PUBLISHED, PageRequest.of(0, 1)).getTotalElements();
        long draftPosts = postRepository.findByStatus(PostStatus.DRAFT, PageRequest.of(0, 1)).getTotalElements();

        return StatsResponse.builder()
                .totalUsers(totalUsers)
                .totalPosts(totalPosts)
                .totalComments(totalComments)
                .totalLikes(totalLikes)
                .publishedPosts(publishedPosts)
                .draftPosts(draftPosts)
                .build();
    }

    @Transactional
    public void deletePost(UUID postId) {
        if (!postRepository.existsById(postId)) {
            throw new ResourceNotFoundException("Post", "id", postId);
        }
        postRepository.deleteById(postId);
    }

    @Transactional
    public void deleteComment(UUID commentId) {
        if (!commentRepository.existsById(commentId)) {
            throw new ResourceNotFoundException("Comment", "id", commentId);
        }
        commentRepository.deleteById(commentId);
    }

    public byte[] exportUsersToCsv() {
        StringWriter stringWriter = new StringWriter();
        CSVWriter csvWriter = new CSVWriter(stringWriter);

        String[] header = {"ID", "Email", "Username", "Role", "Is Verified", "Is Banned", "Created At"};
        csvWriter.writeNext(header);

        userRepository.findAll().forEach(user -> {
            String[] row = {
                    user.getId().toString(),
                    user.getEmail(),
                    user.getUsername(),
                    user.getRole().name(),
                    user.getIsVerified().toString(),
                    user.getIsBanned().toString(),
                    user.getCreatedAt().toString()
            };
            csvWriter.writeNext(row);
        });

        try {
            csvWriter.close();
        } catch (Exception e) {
            // ignore
        }

        return stringWriter.toString().getBytes();
    }

    public byte[] exportPostsToCsv() {
        StringWriter stringWriter = new StringWriter();
        CSVWriter csvWriter = new CSVWriter(stringWriter);

        String[] header = {"ID", "Title", "Slug", "Status", "Author", "Views Count", "Created At"};
        csvWriter.writeNext(header);

        postRepository.findAll().forEach(post -> {
            String[] row = {
                    post.getId().toString(),
                    post.getTitle(),
                    post.getSlug(),
                    post.getStatus().name(),
                    post.getAuthor() != null ? post.getAuthor().getUsername() : "N/A",
                    post.getViewsCount().toString(),
                    post.getCreatedAt().toString()
            };
            csvWriter.writeNext(row);
        });

        try {
            csvWriter.close();
        } catch (Exception e) {
            // ignore
        }

        return stringWriter.toString().getBytes();
    }

    private User getUserById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
    }

    private AdminUserResponse mapToAdminUserResponse(User user) {
        return AdminUserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .username(user.getUsername())
                .role(user.getRole())
                .isVerified(user.getIsVerified())
                .isBanned(user.getIsBanned())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
