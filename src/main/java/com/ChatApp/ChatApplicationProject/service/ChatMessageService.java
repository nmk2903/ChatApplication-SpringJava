package com.ChatApp.ChatApplicationProject.service;

import com.ChatApp.ChatApplicationProject.dto.request.ChatMessageGroupRequest;
import com.ChatApp.ChatApplicationProject.dto.request.ChatMessageRequest;
import com.ChatApp.ChatApplicationProject.dto.response.ChatMessageResponse;
import com.ChatApp.ChatApplicationProject.entity.ChatModel.ChatMessage;
import com.ChatApp.ChatApplicationProject.entity.ChatModel.GroupChat;
import com.ChatApp.ChatApplicationProject.entity.ChatModel.GroupChatMember;
import com.ChatApp.ChatApplicationProject.entity.User;
import com.ChatApp.ChatApplicationProject.exception.AppException;
import com.ChatApp.ChatApplicationProject.exception.ErrorCode;
import com.ChatApp.ChatApplicationProject.repository.ChatMessageRepository;
import com.ChatApp.ChatApplicationProject.repository.GroupChatMemberRepository;
import com.ChatApp.ChatApplicationProject.repository.GroupChatRepository;
import com.ChatApp.ChatApplicationProject.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ChatMessageService {
    ChatMessageRepository chatMessageRepository;
    GroupChatRepository groupChatRepository;
    GroupChatMemberRepository groupChatMemberRepository;
    UserRepository userRepository;

    public void sendMessage(ChatMessageRequest messageRequest) {
        GroupChat groupChat;

        if (messageRequest.getGroupId() == null) {
            groupChat = getOrCreatePrivateGroup(messageRequest.getSenderId(), messageRequest.getReceiverId());
        } else {
            groupChat = groupChatRepository.findById(messageRequest.getGroupId())
                    .orElseThrow(() -> new AppException(ErrorCode.GROUP_KHONG_TON_TAI));
        }

        User sender = userRepository.findById(messageRequest.getSenderId())
                .orElseThrow(() -> new AppException(ErrorCode.USER_KHONG_TON_TAI));

        ChatMessage chatMessage = ChatMessage.builder()
                .content(messageRequest.getContent())
                .senderId(sender)
                .groupChat(groupChat)
                .sentAt(LocalDateTime.now().withNano(0))
                .build();

        chatMessageRepository.save(chatMessage);
    }

    GroupChat getOrCreatePrivateGroup(String userAId, String userBId) {
        return groupChatRepository.findPrivateChatBetween(userAId, userBId)
                .orElseGet(() -> {
                    GroupChat newChat = groupChatRepository.save(
                            GroupChat.builder()
                                    .isGroup(false)
                                    .build()
                    );

                    User userA = userRepository.findById(userAId).orElseThrow(() -> new AppException(ErrorCode.USER_KHONG_TON_TAI));
                    User userB = userRepository.findById(userBId).orElseThrow(() -> new AppException(ErrorCode.USER_KHONG_TON_TAI));

                    groupChatMemberRepository.saveAll(List.of(
                            GroupChatMember.builder().user(userA).group(newChat).build(),
                            GroupChatMember.builder().user(userB).group(newChat).build()
                    ));

                    return newChat;
                });
    }

    public List<ChatMessage> get5LastMessage(ChatMessageGroupRequest request){
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize(), Sort.by(Sort.Direction.DESC, "sentAt"));
        return chatMessageRepository.findByGroupChatIdOrderBySentAtDesc(request.getGroupId(), pageable).toList();
    }
}
