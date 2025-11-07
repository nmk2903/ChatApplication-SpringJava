package com.ChatApp.ChatApplicationProject.controller;

import com.ChatApp.ChatApplicationProject.dto.request.ChatMessageRequest;
import com.ChatApp.ChatApplicationProject.dto.request.ChatMessageUpdateRequest;
import com.ChatApp.ChatApplicationProject.dto.response.ApiResponse;
import com.ChatApp.ChatApplicationProject.dto.response.ChatMessageResponse;
import com.ChatApp.ChatApplicationProject.dto.response.UserSearchResponse;
import com.ChatApp.ChatApplicationProject.service.ChatMessageService;
import com.ChatApp.ChatApplicationProject.service.GroupChatMemberService;
import com.ChatApp.ChatApplicationProject.service.SystemWebSocketService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ChatMessageController {

    ChatMessageService chatMessageService;
    GroupChatMemberService groupChatMemberService;
    SimpMessagingTemplate simpMessagingTemplate;
    SystemWebSocketService systemWebSocketService;


//    @PostMapping("/send")
//    public ApiResponse<Object> sendMessage(@RequestBody ChatMessageRequest request){
//        chatMessageService.sendMessage(request);
//
//    }

    @GetMapping("/{groupId}")
    public ApiResponse<List<ChatMessageResponse>> getMessageHistory(@PathVariable String groupId, @RequestParam(defaultValue = "0") int page) {
        return ApiResponse.<List<ChatMessageResponse>>builder()
                .result(chatMessageService.getMessageHistory(groupId, page))
                .build();
    }

    //Void vi cai group no se gui toan bo nguoi trong group do (bao gom ca chinh minh) cho nen khong can return de hien thi
    //len FE, FE no se tu xu ly
    //Stream bat phai dung return nen dung foreach


    @PostMapping("/send-message")
    @MessageMapping("/send-message")
    public void sendMessage(@RequestBody ChatMessageRequest chatMessageRequest) {
        ChatMessageResponse chatMessageResponse =  chatMessageService.save(chatMessageRequest);
        List<UserSearchResponse> members = groupChatMemberService.getMembersOfGroup(chatMessageRequest.getGroupChatId());

        systemWebSocketService.sendToUsers(members,"/queue/messages",chatMessageResponse);

//        members.forEach(member -> {
//            simpMessagingTemplate.convertAndSendToUser(member.getId(), "/queue/messages", chatMessageResponse);
//        });
    }
    @PutMapping("/{messageId}")
    public ApiResponse<ChatMessageResponse> editMessage(@PathVariable String messageId, @RequestBody ChatMessageUpdateRequest request) {
        return ApiResponse.<ChatMessageResponse>builder()
                .result(chatMessageService.update(messageId, request))
                .build();
    }

    @DeleteMapping("/{messageId}")
    public ApiResponse<ChatMessageResponse> deleteMessage(@PathVariable String messageId) {
        return ApiResponse.<ChatMessageResponse>builder()
                .result(chatMessageService.delete(messageId))
                .build();
    }

}
