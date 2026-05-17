package com.uniblog.common.mapper;

import com.uniblog.user.Role;
import com.uniblog.user.User;
import com.uniblog.admin.dto.AdminUserResponse;
import com.uniblog.user.dto.UserProfileResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.time.LocalDateTime;
import java.util.UUID;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(source = "isVerified", target = "isVerified")
    @Mapping(source = "createdAt", target = "createdAt")
    UserProfileResponse toUserProfileResponse(User user);

    AdminUserResponse toAdminUserResponse(User user);

    @Named("roleToString")
    default String roleToString(Role role) {
        return role != null ? role.name() : null;
    }

    @Named("stringToRole")
    default Role stringToRole(String role) {
        return role != null ? Role.valueOf(role) : null;
    }
}
