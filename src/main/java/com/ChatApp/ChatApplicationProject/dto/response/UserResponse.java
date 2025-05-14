package com.ChatApp.ChatApplicationProject.dto.response;

import com.ChatApp.ChatApplicationProject.entity.Role;
import com.ChatApp.ChatApplicationProject.enums.UserStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserResponse {
    String id;
    String username;
    String fullName;
    Set<Role> roles;
    UserStatus status;
}
