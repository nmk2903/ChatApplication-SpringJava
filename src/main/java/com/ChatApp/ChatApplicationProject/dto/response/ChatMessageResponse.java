package com.ChatApp.ChatApplicationProject.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class ChatMessageResponse {
    String id;
    String content;
    LocalDateTime sentAt;
    String username;
    String groupChatId;
}
