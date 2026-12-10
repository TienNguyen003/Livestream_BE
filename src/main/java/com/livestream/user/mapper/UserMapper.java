package com.livestream.user.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import com.livestream.user.dto.request.UserCreationRequest;
import com.livestream.user.dto.request.UserUpdateRequest;
import com.livestream.user.dto.response.UserResponse;
import com.livestream.user.entity.Users;

@Mapper(componentModel = "spring")
public interface UserMapper {
    Users toUser(UserCreationRequest request);

    UserResponse toUserResponse(Users user);

    void updateUser(@MappingTarget Users user, UserUpdateRequest request);
}
