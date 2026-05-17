package com.uniblog.common.mapper;

import com.uniblog.user.Subscription;
import com.uniblog.user.dto.SubscriptionResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SubscriptionMapper {

    default SubscriptionResponse toSubscriptionResponse(com.uniblog.user.User user) {
        if (user == null) {
            return null;
        }
        return SubscriptionResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .avatarUrl(user.getAvatarUrl())
                .build();
    }
}
