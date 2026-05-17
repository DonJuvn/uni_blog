package com.uniblog.comment;

import com.uniblog.common.exception.BadRequestException;
import com.uniblog.common.exception.ForbiddenException;
import com.uniblog.common.exception.ResourceNotFoundException;
import com.uniblog.comment.dto.CommentCreateRequest;
import com.uniblog.comment.dto.CommentResponse;
import com.uniblog.comment.dto.CommentUpdateRequest;
import com.uniblog.post.Post;
import com.uniblog.post.PostRepository;
import com.uniblog.user.Role;
import com.uniblog.user.User;
import com.uniblog.user.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    public List<CommentResponse> getCommentsByPostId(UUID postId) {
        if (!postRepository.existsById(postId)) {
            throw new ResourceNotFoundException("Post", "id", postId);
        }

        List<Comment> comments = commentRepository.findByPostIdAndIsDeletedFalseOrderByCreatedAtAsc(postId);
        return buildCommentTree(comments);
    }

    @Transactional
    public CommentResponse addComment(UUID postId, CommentCreateRequest request, String username) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post", "id", postId));

        User author = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        Comment parent = null;
        if (request.getParentId() != null) {
            parent = commentRepository.findById(request.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent comment", "id", request.getParentId()));

            if (!parent.getPost().getId().equals(postId)) {
                throw new BadRequestException("Parent comment does not belong to the specified post");
            }
        }

        Comment comment = Comment.builder()
                .post(post)
                .author(author)
                .parent(parent)
                .body(request.getBody())
                .isDeleted(false)
                .build();

        Comment savedComment = commentRepository.save(comment);
        return toCommentResponse(savedComment);
    }

    @Transactional
    public CommentResponse updateComment(UUID id, CommentUpdateRequest request, String username) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", id));

        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        if (!comment.getAuthor().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You can only update your own comments");
        }

        comment.setBody(request.getBody());
        Comment updatedComment = commentRepository.save(comment);
        return toCommentResponse(updatedComment);
    }

    @Transactional
    public void deleteComment(UUID id, String username) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", id));

        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        if (!comment.getAuthor().getId().equals(currentUser.getId()) &&
            !currentUser.getRole().equals(Role.MODERATOR) &&
            !currentUser.getRole().equals(Role.ADMIN)) {
            throw new ForbiddenException("You can only delete your own comments");
        }

        comment.setIsDeleted(true);
        comment.setBody("[deleted]");
        commentRepository.save(comment);
    }

    private List<CommentResponse> buildCommentTree(List<Comment> comments) {
        List<CommentResponse> responseList = comments.stream()
                .map(this::toCommentResponse)
                .collect(Collectors.toList());

        List<CommentResponse> rootComments = new ArrayList<>();
        for (CommentResponse comment : responseList) {
            if (comment.getParentId() == null) {
                rootComments.add(comment);
            } else {
                addToParent(rootComments, comment);
            }
        }

        return rootComments;
    }

    private void addToParent(List<CommentResponse> comments, CommentResponse child) {
        for (CommentResponse comment : comments) {
            if (comment.getId().equals(child.getParentId())) {
                if (comment.getChildComments() == null) {
                    comment.setChildComments(new ArrayList<>());
                }
                comment.getChildComments().add(child);
                return;
            }
            if (comment.getChildComments() != null && !comment.getChildComments().isEmpty()) {
                addToParent(comment.getChildComments(), child);
            }
        }
    }

    private CommentResponse toCommentResponse(Comment comment) {
        return CommentResponse.builder()
                .id(comment.getId())
                .body(comment.getBody())
                .isDeleted(comment.getIsDeleted())
                .authorName(comment.getAuthor().getUsername())
                .authorAvatarUrl(comment.getAuthor().getAvatarUrl())
                .parentId(comment.getParent() != null ? comment.getParent().getId() : null)
                .childComments(new ArrayList<>())
                .createdAt(comment.getCreatedAt())
                .updatedAt(comment.getUpdatedAt())
                .build();
    }
}
