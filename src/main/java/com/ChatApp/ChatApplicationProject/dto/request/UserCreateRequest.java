package com.ChatApp.ChatApplicationProject.dto.request;

import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserCreateRequest {
    @Size(min= 1, message = "USERNAME_KHONG_HOP_LE")
    String username;

    @Size(min=1, message = "PASSWORD_KHONG_HOP_LE")
    String password;
    String fullName;
}
