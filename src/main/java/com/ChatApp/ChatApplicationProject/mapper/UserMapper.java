package com.ChatApp.ChatApplicationProject.mapper;

import com.ChatApp.ChatApplicationProject.dto.request.UserCreateRequest;
import com.ChatApp.ChatApplicationProject.dto.request.UserUpdateRequest;
import com.ChatApp.ChatApplicationProject.dto.response.UserResponse;
import com.ChatApp.ChatApplicationProject.dto.response.UserSearchResponse;
import com.ChatApp.ChatApplicationProject.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserMapper {
    User toUser(UserCreateRequest request);

//    @Mapping(source = "fullName", target = "username")
//    @Mapping(target = "fullName", ignore = true)
    UserResponse toUserResponse(User user);
    UserSearchResponse toUserSearchResponse(User user);
    @Mapping(target = "roles", ignore = true)
    void updateUser(@MappingTarget User user, UserUpdateRequest request);
}
