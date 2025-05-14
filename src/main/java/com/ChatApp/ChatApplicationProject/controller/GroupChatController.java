package com.ChatApp.ChatApplicationProject.controller;

import com.ChatApp.ChatApplicationProject.dto.request.GroupChatRequest;
import com.ChatApp.ChatApplicationProject.dto.response.ApiResponse;
import com.ChatApp.ChatApplicationProject.dto.response.GroupChatResponse;
import com.ChatApp.ChatApplicationProject.entity.ChatModel.GroupChat;
import com.ChatApp.ChatApplicationProject.service.ChatMessageService;
import com.ChatApp.ChatApplicationProject.service.GroupChatService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/group-chat")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GroupChatController {

    GroupChatService groupChatService;

    @PostMapping("/createGroup")
    public ApiResponse<GroupChatResponse> createGroup(@RequestBody GroupChatRequest request){
        return ApiResponse.<GroupChatResponse>builder()
                .result(groupChatService.createGroupChat(request))
                .build();
    }

}
