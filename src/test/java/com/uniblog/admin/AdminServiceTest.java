package com.uniblog.admin;

import com.uniblog.comment.CommentRepository;
import com.uniblog.like.LikeRepository;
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
import org.springframework.data.domain.*;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PostRepository postRepository;

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private LikeRepository likeRepository;

    @InjectMocks
    private AdminService adminService;

    private User testUser;
    private User adminUser;
    private Pageable pageable;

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

        adminUser = User.builder()
                .id(UUID.randomUUID())
                .email("admin@example.com")
                .username("admin")
                .passwordHash("encodedPassword")
                .role(Role.ADMIN)
                .isVerified(true)
                .isBanned(false)
                .build();

        pageable = PageRequest.of(0, 10, Sort.by("username"));
    }

    @Test
    void getAllUsers_paginated() {
        List<User> users = Arrays.asList(testUser, adminUser);
        Page<User> usersPage = new PageImpl<>(users, pageable, 2);

        when(userRepository.findAll(any(Pageable.class))).thenReturn(usersPage);

        Page<User> result = adminService.getAllUsers(0, 10);

        assertNotNull(result);
        assertEquals(2, result.getTotalElements());
        assertEquals(2, result.getContent().size());
        verify(userRepository).findAll(pageable);
    }

    @Test
    void changeUserRole_success() {
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        adminService.changeUserRole(testUser.getId(), Role.MODERATOR);

        assertEquals(Role.MODERATOR, testUser.getRole());
        verify(userRepository).save(testUser);
    }

    @Test
    void changeUserRole_userNotFound_throwsException() {
        when(userRepository.findById(UUID.randomUUID())).thenReturn(Optional.empty());

        assertThrows(com.uniblog.common.exception.ResourceNotFoundException.class, () ->
                adminService.changeUserRole(UUID.randomUUID(), Role.ADMIN)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void toggleBan_success() {
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        adminService.toggleBan(testUser.getId());

        assertTrue(testUser.getIsBanned());
        verify(userRepository).save(testUser);
    }

    @Test
    void toggleBan_unbanSuccess() {
        testUser.setIsBanned(true);

        when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        adminService.toggleBan(testUser.getId());

        assertFalse(testUser.getIsBanned());
        verify(userRepository).save(testUser);
    }

    @Test
    void getStats_returnsCorrectCounts() {
        when(userRepository.count()).thenReturn(100L);
        when(postRepository.count()).thenReturn(50L);
        when(commentRepository.count()).thenReturn(200L);
        when(likeRepository.count()).thenReturn(500L);

        Map<String, Long> stats = adminService.getStats();

        assertNotNull(stats);
        assertEquals(100L, stats.get("totalUsers"));
        assertEquals(50L, stats.get("totalPosts"));
        assertEquals(200L, stats.get("totalComments"));
        assertEquals(500L, stats.get("totalLikes"));
    }

    @Test
    void getBannedUsers_returnsOnlyBanned() {
        User bannedUser = User.builder()
                .id(UUID.randomUUID())
                .email("banned@example.com")
                .username("banned")
                .role(Role.STUDENT)
                .isBanned(true)
                .build();

        List<User> bannedUsers = Arrays.asList(bannedUser);
        Page<User> bannedPage = new PageImpl<>(bannedUsers, pageable, 1);

        when(userRepository.findByIsBannedTrue(any(Pageable.class))).thenReturn(bannedPage);

        Page<User> result = adminService.getBannedUsers(0, 10);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertTrue(result.getContent().get(0).getIsBanned());
    }

    @Test
    void deletePost_success() {
        UUID postId = UUID.randomUUID();
        doNothing().when(postRepository).deleteById(postId);

        adminService.deletePost(postId);

        verify(postRepository).deleteById(postId);
    }

    @Test
    void deleteComment_success() {
        UUID commentId = UUID.randomUUID();
        doNothing().when(commentRepository).deleteById(commentId);

        adminService.deleteComment(commentId);

        verify(commentRepository).deleteById(commentId);
    }
}
