package com.ChatApp.ChatApplicationProject.dto.response;

import com.ChatApp.ChatApplicationProject.enums.UserStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserSearchResponse {
    String id;
    String username;
    String fullName;
    UserStatus status;
}
