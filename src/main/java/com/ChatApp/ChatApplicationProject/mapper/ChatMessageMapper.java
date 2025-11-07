package com.ChatApp.ChatApplicationProject.mapper;

import com.ChatApp.ChatApplicationProject.dto.response.ChatMessageResponse;
import com.ChatApp.ChatApplicationProject.entity.ChatModel.ChatMessage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ChatMessageMapper {

    default List<ChatMessageResponse> toChatMessageResponse(Page<ChatMessage> chatMessages) {
        return chatMessages.stream()
                .map(this::toChatMessageResponse)
                .toList();
    }

//    default List<ChatMessageResponse> toChatMessageResponse(Page<ChatMessage> chatMessages) {
//        return chatMessages.stream()
//                .map(message -> ChatMessageResponse.builder()
//                        .id(message.getId())
//                        .content(message.getContent())
//                        .sentAt(message.getSentAt())
//                        .username(message.getSenderId().getUsername())
//                        .build())
//                .toList();
//    }

    @Mapping(source = "senderId.username", target = "username")
    @Mapping(source = "groupChat.id", target = "groupChatId")
    ChatMessageResponse toChatMessageResponse(ChatMessage chatMessage);

//    default ChatMessage toChatMessage(ChatMessageRequest chatMessageRequest){
//        return ChatMessage.builder()
//                .content(chatMessageRequest.getContent())
//                .sentAt(LocalDateTime.now().withNano(0))
//                .groupChat(chatMessageRequest.getGroupId())
//                .senderId(chatMessageRequest.getSenderId())
//                .build();
//    }

}
