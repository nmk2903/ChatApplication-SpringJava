package com.ChatApp.ChatApplicationProject.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PostResponse {
    String id;
    String content;
    String image;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
    String ownerName;
}
