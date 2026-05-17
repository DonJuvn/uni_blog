package com.uniblog.common.mapper;

import com.uniblog.notification.Notification;
import com.uniblog.notification.dto.NotificationResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface NotificationMapper {

    @Mapping(source = "isRead", target = "isRead")
    @Mapping(source = "createdAt", target = "createdAt")
    NotificationResponse toNotificationResponse(Notification notification);
}
