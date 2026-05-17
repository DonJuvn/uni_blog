package com.uniblog.admin.dto;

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
public class AdminUserResponse {

    private UUID id;
    private String email;
    private String username;
    private Role role;
    private Boolean isVerified;
    private Boolean isBanned;
    private LocalDateTime createdAt;
}
