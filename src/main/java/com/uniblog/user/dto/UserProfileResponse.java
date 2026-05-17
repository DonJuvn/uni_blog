package com.uniblog.user.dto;

import com.uniblog.user.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfileResponse {

    private UUID id;
    private String email;
    private String username;
    private Role role;
    private String avatarUrl;
    private Boolean isVerified;
    private LocalDateTime createdAt;
    private Long postsCount;
    private Long subscribersCount;
}
