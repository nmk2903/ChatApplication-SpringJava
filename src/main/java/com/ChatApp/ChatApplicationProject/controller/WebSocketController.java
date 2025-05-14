package com.ChatApp.ChatApplicationProject.controller;

import com.ChatApp.ChatApplicationProject.dto.response.ApiResponse;
import com.ChatApp.ChatApplicationProject.dto.response.UserSearchResponse;
import com.ChatApp.ChatApplicationProject.dto.response.WebSocketResponse;
import com.ChatApp.ChatApplicationProject.enums.WebSocketType;
import com.ChatApp.ChatApplicationProject.service.UserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class WebSocketController {

    private final UserService userService;

    @MessageMapping("/active") //Client gui toi /app/active
    @SendTo("/topic/active") // Sv gui toi client co sub /topic/active
    public ApiResponse<WebSocketResponse<UserSearchResponse>> activeUserHandle(String id){
        UserSearchResponse u = userService.getUserById(id);

        WebSocketResponse<UserSearchResponse> wsResponse = WebSocketResponse.<UserSearchResponse>builder()
                .type(WebSocketType.JOINED)
                .result(u)
                .build();

        return ApiResponse.<WebSocketResponse<UserSearchResponse>>builder()
                .result(wsResponse)
                .build();
    }

    @MessageMapping("/disconnect") //Client gui toi /app/disconnect\
    @SendTo("/topic/active")
    public ApiResponse<WebSocketResponse<UserSearchResponse>> disconnectUserHandle(String id){
        UserSearchResponse u = userService.userDisconnected(id);
        log.info("DA DISCONNECT");
        WebSocketResponse<UserSearchResponse> wsResponse = WebSocketResponse.<UserSearchResponse>builder()
                .type(WebSocketType.DISCONNECT)
                .result(u)
                .build();

        return ApiResponse.<WebSocketResponse<UserSearchResponse>>builder()
                .result(wsResponse)
                .build();
    }

}
