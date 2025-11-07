package com.ChatApp.ChatApplicationProject.service;

import com.ChatApp.ChatApplicationProject.dto.request.ChatMessageRequest;
import com.ChatApp.ChatApplicationProject.dto.request.ChatMessageUpdateRequest;
import com.ChatApp.ChatApplicationProject.dto.response.ChatMessageResponse;
import com.ChatApp.ChatApplicationProject.entity.ChatModel.ChatMessage;
import com.ChatApp.ChatApplicationProject.entity.ChatModel.GroupChat;
import com.ChatApp.ChatApplicationProject.entity.ChatModel.GroupChatMember;
import com.ChatApp.ChatApplicationProject.entity.User;
import com.ChatApp.ChatApplicationProject.exception.AppException;
import com.ChatApp.ChatApplicationProject.exception.ErrorCode;
import com.ChatApp.ChatApplicationProject.mapper.ChatMessageMapper;
import com.ChatApp.ChatApplicationProject.repository.ChatMessageRepository;
import com.ChatApp.ChatApplicationProject.repository.GroupChatMemberRepository;
import com.ChatApp.ChatApplicationProject.repository.GroupChatRepository;
import com.ChatApp.ChatApplicationProject.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ChatMessageService {
    ChatMessageRepository chatMessageRepository;
    ChatMessageMapper chatMessageMapper;
    GroupChatRepository groupChatRepository;
    GroupChatMemberRepository groupChatMemberRepository;
    UserRepository userRepository;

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

    public List<ChatMessageResponse> getMessageHistory(String groupId, int page) {
        var context = SecurityContextHolder.getContext();
        String id = context.getAuthentication().getName();
        GroupChat group = groupChatRepository.findById(groupId).orElseThrow(() -> new AppException(ErrorCode.GROUP_KHONG_TON_TAI));
        checkIsMember(group,id);
        Page<ChatMessage> messages = chatMessageRepository
                .findByGroupChatIdOrderBySentAtDesc(
                        groupId,
                        PageRequest.of(page, 10)
                );
        return chatMessageMapper.toChatMessageResponse(messages);
    }

    public ChatMessageResponse save(ChatMessageRequest request) {



        GroupChat group = groupChatRepository.findById(request.getGroupChatId()).orElseThrow(() -> new AppException(ErrorCode.GROUP_KHONG_TON_TAI));

        checkIsMember(group,request.getSenderId());

        User u = userRepository.findUserById(request.getSenderId());

        ChatMessage chatMessage = ChatMessage.builder()
                .content(request.getContent())
                .sentAt(LocalDateTime.now().withNano(0))
                .groupChat(group)
                .senderId(u)
                .build();

        //Sau khi nhan tin xong thi cap nhat thoi gian lastmessage cua groupchat
        group.setLastMessageTime(chatMessage.getSentAt());
        groupChatRepository.save(group);
        chatMessageRepository.save(chatMessage);

        return chatMessageMapper.toChatMessageResponse(chatMessage);
    }

    public ChatMessageResponse update(String id, ChatMessageUpdateRequest request) {
        ChatMessage chat = chatMessageRepository.findById(id).orElseThrow(() -> new AppException(ErrorCode.CHAT_KHONG_TON_TAI));
        chat.setContent(request.getContent());
        chatMessageRepository.save(chat);
        return chatMessageMapper.toChatMessageResponse(chat);
    }

    public ChatMessageResponse delete(String id) {
        ChatMessage chat = chatMessageRepository.findById(id).orElseThrow(() -> new AppException(ErrorCode.CHAT_KHONG_TON_TAI));
        chat.setContent("Tin nhắn đã được thu hồi");
        chatMessageRepository.save(chat);
        return chatMessageMapper.toChatMessageResponse(chat);
    }

    private void checkIsMember(GroupChat group, String userId) {
        boolean isMember = group.getMembers().stream()
                .anyMatch(m -> m.getUser().getId().equals(userId));
        if (!isMember) {
            throw new AppException(ErrorCode.USER_KHONG_CO_QUYEN);
        }
    }
}
