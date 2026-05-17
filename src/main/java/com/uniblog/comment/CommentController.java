package com.uniblog.comment;

import com.uniblog.comment.dto.CommentCreateRequest;
import com.uniblog.comment.dto.CommentResponse;
import com.uniblog.comment.dto.CommentUpdateRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @GetMapping("/posts/{id}/comments")
    public ResponseEntity<List<CommentResponse>> getCommentsByPostId(@PathVariable UUID id) {
        List<CommentResponse> comments = commentService.getCommentsByPostId(id);
        return ResponseEntity.ok(comments);
    }

    @PostMapping("/posts/{id}/comments")
    public ResponseEntity<CommentResponse> addComment(
            @PathVariable UUID id,
            @Valid @RequestBody CommentCreateRequest request) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        CommentResponse response = commentService.addComment(id, request, username);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/comments/{id}")
    public ResponseEntity<CommentResponse> updateComment(
            @PathVariable UUID id,
            @Valid @RequestBody CommentUpdateRequest request) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        CommentResponse response = commentService.updateComment(id, request, username);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/comments/{id}")
    public ResponseEntity<Void> deleteComment(@PathVariable UUID id) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        commentService.deleteComment(id, username);
        return ResponseEntity.noContent().build();
    }
}
