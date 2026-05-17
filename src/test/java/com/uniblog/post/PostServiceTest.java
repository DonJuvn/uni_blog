package com.uniblog.post;

import com.uniblog.common.exception.ForbiddenException;
import com.uniblog.common.exception.ResourceNotFoundException;
import com.uniblog.comment.CommentRepository;
import com.uniblog.like.LikeRepository;
import com.uniblog.post.dto.PostCreateRequest;
import com.uniblog.post.dto.PostListResponse;
import com.uniblog.post.dto.PostResponse;
import com.uniblog.post.dto.PostUpdateRequest;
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
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private TagRepository tagRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private LikeRepository likeRepository;

    @Mock
    private CommentRepository commentRepository;

    @InjectMocks
    private PostService postService;

    private User testUser;
    private User adminUser;
    private Category testCategory;
    private Tag testTag;
    private Post testPost;

    @BeforeEach
    void setUp() throws Exception {
        testUser = User.builder()
                .email("teacher@example.com")
                .username("teacher")
                .passwordHash("encodedPassword")
                .role(Role.TEACHER)
                .isVerified(true)
                .isBanned(false)
                .build();
        setId(testUser, UUID.randomUUID());

        adminUser = User.builder()
                .email("admin@example.com")
                .username("admin")
                .passwordHash("encodedPassword")
                .role(Role.ADMIN)
                .isVerified(true)
                .isBanned(false)
                .build();
        setId(adminUser, UUID.randomUUID());

        testCategory = Category.builder()
                .name("Technology")
                .slug("technology")
                .description("Tech related posts")
                .build();
        setId(testCategory, UUID.randomUUID());

        testTag = Tag.builder()
                .name("Java")
                .slug("java")
                .build();
        setId(testTag, UUID.randomUUID());

        testPost = Post.builder()
                .author(testUser)
                .category(testCategory)
                .title("Test Post")
                .slug("test-post")
                .content("Test content")
                .status(PostStatus.PUBLISHED)
                .viewsCount(100)
                .publishedAt(LocalDateTime.now())
                .tags(Set.of(testTag))
                .build();
        setId(testPost, UUID.randomUUID());
    }

    private void setId(Object entity, UUID id) throws Exception {
        Field idField = entity.getClass().getSuperclass() != null
                ? entity.getClass().getSuperclass().getDeclaredField("id")
                : entity.getClass().getDeclaredField("id");
        // Try superclass first (BaseEntity), then the class itself
        try {
            idField = entity.getClass().getSuperclass().getDeclaredField("id");
        } catch (NoSuchFieldException e) {
            idField = entity.getClass().getDeclaredField("id");
        }
        idField.setAccessible(true);
        idField.set(entity, id);
    }

    @Test
    void createPost_success() {
        PostCreateRequest request = PostCreateRequest.builder()
                .title("New Post")
                .content("Post content")
                .categoryId(testCategory.getId())
                .status(PostStatus.PUBLISHED)
                .tagNames(Arrays.asList("Java", "Spring"))
                .build();

        when(userRepository.findByUsername("teacher")).thenReturn(Optional.of(testUser));
        when(categoryRepository.findById(testCategory.getId())).thenReturn(Optional.of(testCategory));
        when(tagRepository.findByName("Java")).thenReturn(Optional.of(testTag));
        when(tagRepository.findByName("Spring")).thenReturn(Optional.empty());
        when(tagRepository.save(any(Tag.class))).thenReturn(testTag);
        when(postRepository.save(any(Post.class))).thenReturn(testPost);
        when(likeRepository.countByPostId(any())).thenReturn(0L);
        when(commentRepository.countByPostIdAndIsDeletedFalse(any())).thenReturn(0L);

        PostResponse response = postService.createPost(request, "teacher");

        assertNotNull(response);
        verify(postRepository).save(any(Post.class));
    }

    @Test
    void getPostById_success() {
        when(postRepository.findById(testPost.getId())).thenReturn(Optional.of(testPost));
        doNothing().when(postRepository).incrementViews(testPost.getId());
        when(likeRepository.countByPostId(testPost.getId())).thenReturn(10L);
        when(commentRepository.countByPostIdAndIsDeletedFalse(testPost.getId())).thenReturn(3L);

        PostResponse response = postService.getPostById(testPost.getId());

        assertNotNull(response);
        assertEquals("Test Post", response.getTitle());
        assertEquals("test-post", response.getSlug());
        assertEquals(10L, response.getLikesCount());
        verify(postRepository).incrementViews(testPost.getId());
    }

    @Test
    void updatePost_byOwner_success() {
        PostUpdateRequest request = PostUpdateRequest.builder()
                .title("Updated Title")
                .content("Updated content")
                .build();

        when(postRepository.findById(testPost.getId())).thenReturn(Optional.of(testPost));
        when(userRepository.findByUsername("teacher")).thenReturn(Optional.of(testUser));
        when(postRepository.save(any(Post.class))).thenReturn(testPost);
        when(likeRepository.countByPostId(any())).thenReturn(0L);
        when(commentRepository.countByPostIdAndIsDeletedFalse(any())).thenReturn(0L);

        PostResponse response = postService.updatePost(testPost.getId(), request, "teacher");

        assertNotNull(response);
        verify(postRepository).save(any(Post.class));
    }

    @Test
    void updatePost_byOtherUser_throwsForbidden() throws Exception {
        User otherUser = User.builder()
                .email("other@example.com")
                .username("other")
                .passwordHash("encodedPassword")
                .role(Role.STUDENT)
                .build();
        setId(otherUser, UUID.randomUUID());

        PostUpdateRequest request = PostUpdateRequest.builder()
                .title("Updated Title")
                .build();

        when(postRepository.findById(testPost.getId())).thenReturn(Optional.of(testPost));
        when(userRepository.findByUsername("other")).thenReturn(Optional.of(otherUser));

        assertThrows(ForbiddenException.class, () ->
                postService.updatePost(testPost.getId(), request, "other")
        );

        verify(postRepository, never()).save(any(Post.class));
    }

    @Test
    void deletePost_byOwner_success() {
        when(postRepository.findById(testPost.getId())).thenReturn(Optional.of(testPost));
        when(userRepository.findByUsername("teacher")).thenReturn(Optional.of(testUser));
        doNothing().when(postRepository).delete(any(Post.class));

        assertDoesNotThrow(() -> postService.deletePost(testPost.getId(), "teacher"));

        verify(postRepository).delete(testPost);
    }

    @Test
    void deletePost_byModerator_success() throws Exception {
        User moderatorUser = User.builder()
                .email("moderator@example.com")
                .username("moderator")
                .passwordHash("encodedPassword")
                .role(Role.MODERATOR)
                .build();
        setId(moderatorUser, UUID.randomUUID());

        when(postRepository.findById(testPost.getId())).thenReturn(Optional.of(testPost));
        when(userRepository.findByUsername("moderator")).thenReturn(Optional.of(moderatorUser));
        doNothing().when(postRepository).delete(any(Post.class));

        assertDoesNotThrow(() -> postService.deletePost(testPost.getId(), "moderator"));

        verify(postRepository).delete(testPost);
    }

    @Test
    void searchPosts_returnsResults() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Post> postsPage = new PageImpl<>(List.of(testPost), pageable, 1);

        when(postRepository.searchPosts("test", pageable)).thenReturn(postsPage);
        when(likeRepository.countByPostId(any())).thenReturn(5L);
        when(commentRepository.countByPostIdAndIsDeletedFalse(any())).thenReturn(1L);

        PostListResponse response = postService.searchPosts("test", 0, 10);

        assertNotNull(response);
        assertEquals(1, response.getContent().size());
        assertEquals(1, response.getTotalElements());
    }
}
