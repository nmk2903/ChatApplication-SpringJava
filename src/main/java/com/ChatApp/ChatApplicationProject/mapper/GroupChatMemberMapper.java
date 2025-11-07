package com.ChatApp.ChatApplicationProject.mapper;

import com.ChatApp.ChatApplicationProject.dto.response.UserSearchResponse;
import com.ChatApp.ChatApplicationProject.entity.ChatModel.GroupChatMember;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface GroupChatMemberMapper {
    @Mapping(source = "user.id",       target = "id")
    @Mapping(source = "user.username", target = "username")
    @Mapping(source = "user.fullName", target = "fullName")
    @Mapping(source = "user.status",   target = "status")
    UserSearchResponse toUserSearchResponse(GroupChatMember member);
}
