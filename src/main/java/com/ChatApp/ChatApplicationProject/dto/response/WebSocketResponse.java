package com.ChatApp.ChatApplicationProject.dto.response;

import com.ChatApp.ChatApplicationProject.enums.WebSocketType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class WebSocketResponse<T> {
    WebSocketType type;
    T result;
}
