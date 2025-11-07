package com.ChatApp.ChatApplicationProject.controller;

import com.ChatApp.ChatApplicationProject.dto.request.GroupChatMemberRequest;
import com.ChatApp.ChatApplicationProject.dto.request.GroupChatRequest;
import com.ChatApp.ChatApplicationProject.dto.response.ApiResponse;
import com.ChatApp.ChatApplicationProject.dto.response.GroupChatResponse;
import com.ChatApp.ChatApplicationProject.dto.response.GroupChatUpdateResponse;
import com.ChatApp.ChatApplicationProject.service.GroupChatService;
import com.ChatApp.ChatApplicationProject.service.SystemWebSocketService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/group-chat")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GroupChatController {

    GroupChatService groupChatService;

    @PostMapping("/createGroup")
    public ApiResponse<GroupChatResponse> createGroup(@RequestBody GroupChatRequest request) {
        GroupChatResponse groupChatResponse = groupChatService.createGroupChat(request);
//        groupChatResponse.getMembers().forEach(member -> {
//            simpMessagingTemplate.convertAndSendToUser(member.getId(), "/queue/messages", groupChatResponse);
//        });

        return ApiResponse.<GroupChatResponse>builder()
                .result(groupChatResponse)
                .build();
    }

//    @GetMapping("/find-group-chat")
//    public ApiResponse<GroupChatResponse> findGroupChat(@RequestParam List<String> members){
//        return ApiResponse.<GroupChatResponse>builder()
//                .result(groupChatService.findGroupChatByMembers(members))
//                .build();
//    }

    @GetMapping("/recent-chats")
    public ApiResponse<List<GroupChatResponse>> getRecentGroupChats() {
        return ApiResponse.<List<GroupChatResponse>>builder()
                .result(groupChatService.findGroupChatsByUserId())
                .build();
    }

    @DeleteMapping("/{groupChatId}")
    public ApiResponse<String> deleteGroupChat(@PathVariable String groupChatId) {
        groupChatService.delete(groupChatId);
        return ApiResponse.<String>builder()
                .result("Đã xóa groupChat")
                .build();
    }

    @DeleteMapping("/{groupChatId}/users/{userId}")
    public ApiResponse<GroupChatUpdateResponse> removeUserFromGroup(@PathVariable String groupChatId, @PathVariable String userId) {
        return ApiResponse.<GroupChatUpdateResponse>builder()
                .result(groupChatService.removeUserFromGroup(groupChatId,userId))
                .build();
    }

    @PutMapping("/{groupChatId}")
    public ApiResponse<GroupChatUpdateResponse> addUserToGroup(@PathVariable String groupChatId, @RequestBody GroupChatMemberRequest request) {
        return ApiResponse.<GroupChatUpdateResponse>builder()
                .result(groupChatService.addUsersToGroup(groupChatId,request))
                .build();
    }

}
