package com.uniblog.comment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentResponse {

    private UUID id;
    private String body;
    private boolean isDeleted;
    private String authorName;
    private String authorAvatarUrl;
    private UUID parentId;
    private List<CommentResponse> childComments;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
