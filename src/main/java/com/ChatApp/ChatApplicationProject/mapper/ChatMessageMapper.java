//package com.ChatApp.ChatApplicationProject.mapper;
//
//import com.ChatApp.ChatApplicationProject.dto.request.ChatMessageRequest;
//import com.ChatApp.ChatApplicationProject.dto.response.ChatMessageResponse;
//import com.ChatApp.ChatApplicationProject.entity.ChatModel.ChatMessage;
//import com.ChatApp.ChatApplicationProject.entity.ChatModel.GroupChat;
//import com.ChatApp.ChatApplicationProject.entity.User;
//import org.mapstruct.Mapper;
//import org.mapstruct.Mapping;
//
//@Mapper(componentModel = "spring")
//public interface ChatMessageMapper {
//    @Mapping(target = "groupChat", source = "groupChat")
//    @Mapping(target = "sender", source = "senderId")
//    @Mapping(target = "sentAt", expression = "java(java.time.LocalDateTime.now().withNano(0))")
//    ChatMessage toEntity(ChatMessageRequest request, User sender, GroupChat groupChat);
//
//    @Mapping(source = "sender.id", target = "senderId")
//    @Mapping(source = "groupChat.id", target = "groupId")
//    ChatMessageResponse toResponse(ChatMessage chatMessage);
//}
