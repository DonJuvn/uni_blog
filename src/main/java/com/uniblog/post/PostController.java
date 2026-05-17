package com.uniblog.post;

import com.uniblog.like.LikeService;
import com.uniblog.like.dto.LikeResponse;
import com.uniblog.post.dto.PostCreateRequest;
import com.uniblog.post.dto.PostListResponse;
import com.uniblog.post.dto.PostResponse;
import com.uniblog.post.dto.PostUpdateRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;
    private final LikeService likeService;

    @PostMapping
    @PreAuthorize("hasAnyRole('TEACHER', 'MODERATOR', 'ADMIN')")
    public ResponseEntity<PostResponse> createPost(@Valid @RequestBody PostCreateRequest request) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        PostResponse response = postService.createPost(request, username);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<PostListResponse> getPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) UUID authorId,
            @RequestParam(required = false) String tag) {
        PostListResponse response = postService.getPosts(page, size, categoryId, authorId, tag);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostResponse> getPostById(@PathVariable UUID id) {
        PostResponse response = postService.getPostById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<PostListResponse> searchPosts(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PostListResponse response = postService.searchPosts(q, page, size);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/feed")
    public ResponseEntity<PostListResponse> getFeed(
            @RequestParam List<UUID> authorIds,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PostListResponse response = postService.getFeed(authorIds, page, size);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PostResponse> updatePost(
            @PathVariable UUID id,
            @Valid @RequestBody PostUpdateRequest request) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        PostResponse response = postService.updatePost(id, request, username);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(@PathVariable UUID id) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        postService.deletePost(id, username);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/like")
    public ResponseEntity<LikeResponse> toggleLike(@PathVariable UUID id) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        LikeResponse response = likeService.toggleLike(id, username);
        return ResponseEntity.ok(response);
    }
}
