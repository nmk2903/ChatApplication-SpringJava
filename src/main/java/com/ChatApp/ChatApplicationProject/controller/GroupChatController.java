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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/group-chat")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GroupChatController {

    GroupChatService groupChatService;
    private final RestClient.Builder builder;

    @PostMapping("/createGroup")
    public ApiResponse<GroupChatResponse> createGroup(@RequestBody GroupChatRequest request){
        return ApiResponse.<GroupChatResponse>builder()
                .result(groupChatService.createGroupChat(request))
                .build();
    }

//    @GetMapping("/find-group-chat")
//    public ApiResponse<GroupChatResponse> findGroupChat(@RequestParam List<String> members){
//        return ApiResponse.<GroupChatResponse>builder()
//                .result(groupChatService.findGroupChatByMembers(members))
//                .build();
//    }

    @GetMapping("/recent-chats/{userId}")
    public ApiResponse<List<GroupChatResponse>> getRecentGroupChats(@PathVariable String userId) {
        return ApiResponse.<List<GroupChatResponse>>builder()
                .result(groupChatService.findGroupChatsByUserId(userId))
                .build();
    }

}
