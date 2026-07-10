package com.mpva.user.mapper;

import com.mpva.user.application.dto.UserResponse;
import com.mpva.user.domain.aggregate.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "firstName", source = "profile.firstName")
    @Mapping(target = "lastName", source = "profile.lastName")
    @Mapping(target = "fullName", source = "profile.fullName")
    @Mapping(target = "dateOfBirth", source = "profile.dateOfBirth")
    @Mapping(target = "gender", source = "profile.gender")
    UserResponse toResponse(User user);
}
