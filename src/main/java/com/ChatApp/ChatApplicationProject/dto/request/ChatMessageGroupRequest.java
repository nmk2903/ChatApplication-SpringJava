package com.ChatApp.ChatApplicationProject.dto.request;

import lombok.*;
import lombok.experimental.FieldDefaults;

//Danh cho viec lay 5 tin nhan gan nhat
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChatMessageGroupRequest {
    String groupId;
    int page;
    int size;
}
