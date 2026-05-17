package com.uniblog.comment;

import com.uniblog.common.exception.ResourceNotFoundException;
import com.uniblog.post.Post;
import com.uniblog.post.PostRepository;
import com.uniblog.user.Role;
import com.uniblog.user.User;
import com.uniblog.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private PostRepository postRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CommentService commentService;

    private User testUser;
    private Post testPost;
    private Comment testComment;
    private Comment parentComment;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(UUID.randomUUID())
                .email("student@example.com")
                .username("student")
                .passwordHash("encodedPassword")
                .role(Role.STUDENT)
                .isVerified(true)
                .isBanned(false)
                .build();

        testPost = Post.builder()
                .id(UUID.randomUUID())
                .author(testUser)
                .title("Test Post")
                .slug("test-post")
                .content("Test content")
                .build();

        parentComment = Comment.builder()
                .id(UUID.randomUUID())
                .post(testPost)
                .author(testUser)
                .body("Parent comment")
                .isDeleted(false)
                .build();

        testComment = Comment.builder()
                .id(UUID.randomUUID())
                .post(testPost)
                .author(testUser)
                .parent(parentComment)
                .body("Test comment")
                .isDeleted(false)
                .build();
    }

    @Test
    void addComment_success() {
        when(postRepository.findById(testPost.getId())).thenReturn(Optional.of(testPost));
        when(userRepository.findByUsername("student")).thenReturn(Optional.of(testUser));
        when(commentRepository.save(any(Comment.class))).thenReturn(testComment);

        Comment result = commentService.addComment(testPost.getId(), "Test comment", null, "student");

        assertNotNull(result);
        verify(commentRepository).save(any(Comment.class));
    }

    @Test
    void addComment_withParentId_success() {
        when(postRepository.findById(testPost.getId())).thenReturn(Optional.of(testPost));
        when(userRepository.findByUsername("student")).thenReturn(Optional.of(testUser));
        when(commentRepository.findById(parentComment.getId())).thenReturn(Optional.of(parentComment));
        when(commentRepository.save(any(Comment.class))).thenReturn(testComment);

        Comment result = commentService.addComment(
                testPost.getId(),
                "Reply comment",
                parentComment.getId(),
                "student"
        );

        assertNotNull(result);
        verify(commentRepository).save(any(Comment.class));
    }

    @Test
    void addComment_postNotFound_throwsException() {
        when(postRepository.findById(UUID.randomUUID())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                commentService.addComment(UUID.randomUUID(), "Test comment", null, "student")
        );
    }

    @Test
    void getCommentsByPostId_returnsTree() {
        List<Comment> comments = Arrays.asList(parentComment, testComment);

        when(commentRepository.findByPostIdAndParentIsNull(testPost.getId()))
                .thenReturn(List.of(parentComment));
        when(commentRepository.findByParentId(parentComment.getId()))
                .thenReturn(List.of(testComment));

        List<Comment> result = commentService.getCommentsByPostId(testPost.getId());

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(parentComment.getBody(), result.get(0).getBody());
    }

    @Test
    void deleteComment_softDelete() {
        when(commentRepository.findById(testComment.getId())).thenReturn(Optional.of(testComment));
        when(commentRepository.save(any(Comment.class))).thenReturn(testComment);

        commentService.deleteComment(testComment.getId(), "student");

        assertTrue(testComment.getIsDeleted());
        verify(commentRepository).save(testComment);
    }

    @Test
    void deleteComment_notAuthor_throwsException() {
        User otherUser = User.builder()
                .id(UUID.randomUUID())
                .email("other@example.com")
                .username("other")
                .build();

        when(commentRepository.findById(testComment.getId())).thenReturn(Optional.of(testComment));
        when(userRepository.findByUsername("other")).thenReturn(Optional.of(otherUser));

        assertThrows(com.uniblog.common.exception.ForbiddenException.class, () ->
                commentService.deleteComment(testComment.getId(), "other")
        );

        verify(commentRepository, never()).save(any(Comment.class));
    }
}
