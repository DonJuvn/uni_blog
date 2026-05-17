package com.uniblog.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StatsResponse {

    private Long totalUsers;
    private Long totalPosts;
    private Long totalComments;
    private Long totalLikes;
    private Long publishedPosts;
    private Long draftPosts;
}
