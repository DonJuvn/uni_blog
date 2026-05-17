package com.uniblog.post.dto;

import com.uniblog.post.dto.TagResponse;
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
public class PostResponse {

    private UUID id;
    private String title;
    private String slug;
    private String content;
    private String coverUrl;
    private String status;
    private Integer viewsCount;
    private long likesCount;
    private long commentsCount;
    private String authorName;
    private String authorAvatarUrl;
    private UUID categoryId;
    private String categoryName;
    private List<TagResponse> tags;
    private LocalDateTime publishedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
