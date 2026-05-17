package com.uniblog.post;

import com.uniblog.common.exception.BadRequestException;
import com.uniblog.common.exception.ForbiddenException;
import com.uniblog.common.exception.ResourceNotFoundException;
import com.uniblog.comment.CommentRepository;
import com.uniblog.like.LikeRepository;
import com.uniblog.post.dto.PostCreateRequest;
import com.uniblog.post.dto.PostListResponse;
import com.uniblog.post.dto.PostResponse;
import com.uniblog.post.dto.PostUpdateRequest;
import com.uniblog.post.dto.TagResponse;
import com.uniblog.user.Role;
import com.uniblog.user.User;
import com.uniblog.user.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final UserRepository userRepository;
    private final LikeRepository likeRepository;
    private final CommentRepository commentRepository;

    @Transactional
    public PostResponse createPost(PostCreateRequest request, String username) {
        User author = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        Category category = null;
        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));
        }

        Post post = Post.builder()
                .author(author)
                .category(category)
                .title(request.getTitle())
                .slug(generateSlug(request.getTitle()))
                .content(request.getContent())
                .coverUrl(request.getCoverUrl())
                .status(request.getStatus() != null ? request.getStatus() : PostStatus.DRAFT)
                .viewsCount(0)
                .publishedAt(request.getStatus() == PostStatus.PUBLISHED ? LocalDateTime.now() : null)
                .build();

        if (request.getStatus() == PostStatus.SCHEDULED) {
            post.setPublishedAt(LocalDateTime.now().plusDays(1)); // Default to tomorrow if not specified
        }

        if (request.getTagNames() != null && !request.getTagNames().isEmpty()) {
            Set<Tag> tags = resolveOrCreateTags(request.getTagNames());
            post.setTags(tags);
        }

        Post savedPost = postRepository.save(post);
        return toPostResponse(savedPost);
    }

    @Transactional
    public PostResponse getPostById(UUID id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post", "id", id));

        postRepository.incrementViews(id);
        post.setViewsCount(post.getViewsCount() + 1);

        return toPostResponse(post);
    }

    @Transactional
    public PostListResponse getPosts(int page, int size, UUID categoryId, UUID authorId, String tag) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Post> postsPage;

        if (tag != null && !tag.isEmpty()) {
            Tag tagEntity = tagRepository.findBySlug(tag)
                    .orElseThrow(() -> new ResourceNotFoundException("Tag", "slug", tag));
            postsPage = postRepository.findAll().stream()
                    .filter(p -> p.getTags().contains(tagEntity))
                    .collect(Collectors.collectingAndThen(
                            Collectors.toList(),
                            list -> createPage(list, pageable)
                    ));
        } else if (authorId != null) {
            postsPage = postRepository.findByAuthorId(authorId, pageable);
        } else if (categoryId != null) {
            postsPage = postRepository.findByCategoryId(categoryId, pageable);
        } else {
            postsPage = postRepository.findAll(pageable);
        }

        return PostListResponse.builder()
                .content(postsPage.getContent().stream()
                        .map(this::toPostResponse)
                        .collect(Collectors.toList()))
                .page(postsPage.getNumber())
                .size(postsPage.getSize())
                .totalElements(postsPage.getTotalElements())
                .totalPages(postsPage.getTotalPages())
                .build();
    }

    @Transactional
    public PostResponse updatePost(UUID id, PostUpdateRequest request, String username) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post", "id", id));

        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        if (!post.getAuthor().getId().equals(currentUser.getId()) &&
            !currentUser.getRole().equals(Role.MODERATOR) &&
            !currentUser.getRole().equals(Role.ADMIN)) {
            throw new ForbiddenException("You can only update your own posts");
        }

        if (request.getTitle() != null && !request.getTitle().isEmpty()) {
            post.setTitle(request.getTitle());
            post.setSlug(generateSlug(request.getTitle()));
        }

        if (request.getContent() != null) {
            post.setContent(request.getContent());
        }

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));
            post.setCategory(category);
        }

        if (request.getCoverUrl() != null) {
            post.setCoverUrl(request.getCoverUrl());
        }

        if (request.getStatus() != null) {
            post.setStatus(request.getStatus());
            if (request.getStatus() == PostStatus.PUBLISHED && post.getPublishedAt() == null) {
                post.setPublishedAt(LocalDateTime.now());
            }
        }

        if (request.getTagNames() != null) {
            Set<Tag> tags = resolveOrCreateTags(request.getTagNames());
            post.setTags(tags);
        }

        Post updatedPost = postRepository.save(post);
        return toPostResponse(updatedPost);
    }

    @Transactional
    public void deletePost(UUID id, String username) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post", "id", id));

        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        if (!post.getAuthor().getId().equals(currentUser.getId()) &&
            !currentUser.getRole().equals(Role.MODERATOR) &&
            !currentUser.getRole().equals(Role.ADMIN)) {
            throw new ForbiddenException("You can only delete your own posts");
        }

        postRepository.delete(post);
    }

    @Transactional
    public PostListResponse searchPosts(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Post> postsPage = postRepository.searchPosts(query, pageable);

        return PostListResponse.builder()
                .content(postsPage.getContent().stream()
                        .map(this::toPostResponse)
                        .collect(Collectors.toList()))
                .page(postsPage.getNumber())
                .size(postsPage.getSize())
                .totalElements(postsPage.getTotalElements())
                .totalPages(postsPage.getTotalPages())
                .build();
    }

    public PostListResponse getFeed(List<UUID> authorIds, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "publishedAt"));
        Page<Post> postsPage = postRepository.findPostsByAuthorIds(authorIds, pageable);

        return PostListResponse.builder()
                .content(postsPage.getContent().stream()
                        .map(this::toPostResponse)
                        .collect(Collectors.toList()))
                .page(postsPage.getNumber())
                .size(postsPage.getSize())
                .totalElements(postsPage.getTotalElements())
                .totalPages(postsPage.getTotalPages())
                .build();
    }

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void publishScheduledPosts() {
        List<Post> scheduledPosts = postRepository.findAll().stream()
                .filter(p -> p.getStatus() == PostStatus.SCHEDULED)
                .filter(p -> p.getPublishedAt() != null && !p.getPublishedAt().isAfter(LocalDateTime.now()))
                .collect(Collectors.toList());

        for (Post post : scheduledPosts) {
            post.setStatus(PostStatus.PUBLISHED);
            postRepository.save(post);
        }
    }

    private String generateSlug(String title) {
        return title.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .trim();
    }

    private Set<Tag> resolveOrCreateTags(List<String> tagNames) {
        Set<Tag> tags = new HashSet<>();
        for (String tagName : tagNames) {
            if (tagName == null || tagName.trim().isEmpty()) {
                continue;
            }
            Tag tag = tagRepository.findByName(tagName.trim())
                    .orElseGet(() -> {
                        String slug = tagName.trim().toLowerCase()
                                .replaceAll("[^a-z0-9\\s-]", "")
                                .replaceAll("\\s+", "-")
                                .replaceAll("-+", "-")
                                .trim();
                        return tagRepository.save(Tag.builder()
                                .name(tagName.trim())
                                .slug(slug)
                                .build());
                    });
            tags.add(tag);
        }
        return tags;
    }

    private PostResponse toPostResponse(Post post) {
        long likesCount = likeRepository.countByPostId(post.getId());
        long commentsCount = commentRepository.countByPostIdAndIsDeletedFalse(post.getId());

        List<TagResponse> tagResponses = post.getTags().stream()
                .map(tag -> TagResponse.builder()
                        .id(tag.getId())
                        .name(tag.getName())
                        .slug(tag.getSlug())
                        .build())
                .collect(Collectors.toList());

        return PostResponse.builder()
                .id(post.getId())
                .title(post.getTitle())
                .slug(post.getSlug())
                .content(post.getContent())
                .coverUrl(post.getCoverUrl())
                .status(post.getStatus().name())
                .viewsCount(post.getViewsCount())
                .likesCount(likesCount)
                .commentsCount(commentsCount)
                .authorName(post.getAuthor().getUsername())
                .authorAvatarUrl(post.getAuthor().getAvatarUrl())
                .categoryId(post.getCategory() != null ? post.getCategory().getId() : null)
                .categoryName(post.getCategory() != null ? post.getCategory().getName() : null)
                .tags(tagResponses)
                .publishedAt(post.getPublishedAt())
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .build();
    }

    private <T> Page<T> createPage(List<T> list, Pageable pageable) {
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), list.size());

        if (start > list.size()) {
            return new org.springframework.data.domain.PageImpl<>(new ArrayList<>(), pageable, list.size());
        }

        return new org.springframework.data.domain.PageImpl<>(
                list.subList(start, end),
                pageable,
                list.size()
        );
    }
}
