package com.ChatApp.ChatApplicationProject.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class GroupChatResponse {
    String id;
    String name;
    boolean isGroup;
    LocalDateTime createdDate;
    ChatMessageResponse lastMessage;
    List<UserSearchResponse> members;
}
