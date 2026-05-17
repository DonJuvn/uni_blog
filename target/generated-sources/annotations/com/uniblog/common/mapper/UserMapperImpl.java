package com.uniblog.common.mapper;

import com.uniblog.admin.dto.AdminUserResponse;
import com.uniblog.user.User;
import com.uniblog.user.dto.UserProfileResponse;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-18T02:21:16+0500",
    comments = "version: 1.6.3, compiler: javac, environment: Java 24.0.2 (Homebrew)"
)
@Component
public class UserMapperImpl implements UserMapper {

    @Override
    public UserProfileResponse toUserProfileResponse(User user) {
        if ( user == null ) {
            return null;
        }

        UserProfileResponse.UserProfileResponseBuilder userProfileResponse = UserProfileResponse.builder();

        userProfileResponse.isVerified( user.getIsVerified() );
        userProfileResponse.createdAt( user.getCreatedAt() );
        userProfileResponse.id( user.getId() );
        userProfileResponse.email( user.getEmail() );
        userProfileResponse.username( user.getUsername() );
        userProfileResponse.role( user.getRole() );
        userProfileResponse.avatarUrl( user.getAvatarUrl() );

        return userProfileResponse.build();
    }

    @Override
    public AdminUserResponse toAdminUserResponse(User user) {
        if ( user == null ) {
            return null;
        }

        AdminUserResponse.AdminUserResponseBuilder adminUserResponse = AdminUserResponse.builder();

        adminUserResponse.id( user.getId() );
        adminUserResponse.email( user.getEmail() );
        adminUserResponse.username( user.getUsername() );
        adminUserResponse.role( user.getRole() );
        adminUserResponse.isVerified( user.getIsVerified() );
        adminUserResponse.isBanned( user.getIsBanned() );
        adminUserResponse.createdAt( user.getCreatedAt() );

        return adminUserResponse.build();
    }
}
