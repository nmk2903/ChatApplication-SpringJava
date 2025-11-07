package com.ChatApp.ChatApplicationProject.mapper;

import com.ChatApp.ChatApplicationProject.dto.response.GroupChatUpdateResponse;
import com.ChatApp.ChatApplicationProject.entity.ChatModel.GroupChat;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

//Use
@Mapper(componentModel = "spring", uses = GroupChatMemberMapper.class)
public interface GroupChatMapper {
    @Mapping(source = "groupName", target = "name")
    @Mapping(source = "group", target = "group")
    GroupChatUpdateResponse toGroupChatUpdateResponse(GroupChat groupChat);
}
