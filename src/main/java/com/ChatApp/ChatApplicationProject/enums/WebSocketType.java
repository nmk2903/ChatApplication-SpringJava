package com.ChatApp.ChatApplicationProject.enums;


import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum WebSocketType {
    JOINED(1, "User đã đăng nhập thành công"),
    DISCONNECT(2, "User đã ngắt kết nối");

    int code;
    String message;

    WebSocketType(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
