package com.ChatApp.ChatApplicationProject.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RoleResponseWithUserId {
    String userId;
    String username;
    Set<RoleResponse> roles;
}
