package com.ChatApp.ChatApplicationProject.service;

import com.ChatApp.ChatApplicationProject.dto.request.GroupChatRequest;
import com.ChatApp.ChatApplicationProject.dto.response.ChatMessageResponse;
import com.ChatApp.ChatApplicationProject.dto.response.GroupChatResponse;
import com.ChatApp.ChatApplicationProject.dto.response.UserSearchResponse;
import com.ChatApp.ChatApplicationProject.entity.ChatModel.ChatMessage;
import com.ChatApp.ChatApplicationProject.entity.ChatModel.GroupChat;
import com.ChatApp.ChatApplicationProject.entity.ChatModel.GroupChatMember;
import com.ChatApp.ChatApplicationProject.entity.User;
import com.ChatApp.ChatApplicationProject.exception.AppException;
import com.ChatApp.ChatApplicationProject.exception.ErrorCode;
import com.ChatApp.ChatApplicationProject.mapper.GroupChatMapper;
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
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class GroupChatService {
    GroupChatRepository groupChatRepository;
    GroupChatMapper groupChatMapper;
    UserRepository userRepository;
    GroupChatMemberRepository groupChatMemberRepository;
    ChatMessageRepository chatMessageRepository;


    public GroupChatResponse createGroupChat(GroupChatRequest request){
        //Neu co 2 nguoi thi khong phai isGroup con lon hon la group
        boolean isGroup = request.getMemberIds().size()>2;

        if (!isGroup) {
            String userA = request.getMemberIds().get(0);
            String userB = request.getMemberIds().get(1);
            //Tim xem da co tin nhan giua hai nguoi chua
            //Tranh Front-end spam tao group tin nhan giua hai
            //Ton tai thi khong can tao group

            Optional<GroupChat> existing = groupChatRepository.findPrivateChatBetween(userA, userB);
            if (existing.isPresent()) {
                GroupChat chat = existing.get();
                return GroupChatResponse.builder()
                        .id(chat.getId())
                        .isGroup(chat.isGroup())
                        .name(chat.getGroupName())
                        .build();
            }
        }

        GroupChat groupChat = GroupChat.builder()
                .isGroup(isGroup)
                .groupName(request.getGroupName())
                .createdDate(LocalDateTime.now().withNano(0))
                .build();

        groupChatRepository.save(groupChat);

        List<GroupChatMember> members = request.getMemberIds().stream()
                .map(id -> GroupChatMember.builder()
                        .group(groupChat)
                        .user(userRepository.findById(id).orElseThrow())
                        .build())
                .toList();

        groupChatMemberRepository.saveAll(members);

        User user = userRepository.findById(request.getMemberIds().get(0))
                .orElseThrow(() -> new AppException(ErrorCode.USER_KHONG_TON_TAI));

        ChatMessage chatMessage = ChatMessage.builder()
                .content(user.getUsername()+" là người tạo Group")
                .senderId(user)
                .groupChat(groupChat)
                .sentAt(LocalDateTime.now().withNano(0))
                .build();

        chatMessageRepository.save(chatMessage);


        return GroupChatResponse.builder()
                .id(groupChat.getId())
                .isGroup(groupChat.isGroup())
                .name(groupChat.getGroupName())
                .build();
    }


    public List<GroupChatResponse> findGroupChatsByUserId(String userId) {
        List<GroupChat> groupChats = groupChatRepository.findGroupChatsByUserId(userId);
        List<GroupChatResponse> responses = new ArrayList<>();

        // 2. Xử lý từng group chat
        for (GroupChat groupChat : groupChats) {
            // Tạo response cơ bản
            GroupChatResponse response = GroupChatResponse.builder()
                    .id(groupChat.getId())
                    .name(groupChat.getGroupName())
                    .isGroup(groupChat.isGroup())
                    .createdDate(groupChat.getCreatedDate())
                    .build();

            // Lấy tin nhắn gần nhất
            Page<ChatMessage> messages = chatMessageRepository
                    .findByGroupChatIdOrderBySentAtDesc(
                            groupChat.getId(),
                            PageRequest.of(0, 1)
                    );

            if (!messages.isEmpty()) {
                ChatMessage lastMessage = messages.getContent().get(0);
                response.setLastMessage(ChatMessageResponse.builder()
                        .id(lastMessage.getId())
                        .content(lastMessage.getContent())
                        .sentAt(lastMessage.getSentAt())
                        .groupId(lastMessage.getGroupChat().getId())
                        .senderId(lastMessage.getSenderId().getId())
                        .build());
            }

            // Lấy danh sách members
            List<GroupChatMember> members = groupChatMemberRepository.findByGroup_Id(groupChat.getId());
            List<UserSearchResponse> userResponses = new ArrayList<>();

            for (GroupChatMember member : members) {
                User user = member.getUser();
                userResponses.add(UserSearchResponse.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .fullName(user.getFullName())
                        .status(user.getStatus())
                        .build());
            }

            response.setMembers(userResponses);
            responses.add(response);
        }

        return responses;
    }

}
