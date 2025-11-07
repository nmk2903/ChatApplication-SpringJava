package com.ChatApp.ChatApplicationProject.dto.request;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AddRoleRequest {
    String userId;
    List<String> roles;
}
