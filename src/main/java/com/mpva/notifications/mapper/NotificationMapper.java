package com.mpva.notifications.mapper;

import com.mpva.notifications.application.dto.NotificationDtos;
import com.mpva.notifications.domain.Notification;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface NotificationMapper {

    NotificationDtos.NotificationResponse toResponse(Notification notification);
}
