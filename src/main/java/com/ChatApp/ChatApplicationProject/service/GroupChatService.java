package com.ChatApp.ChatApplicationProject.service;

import com.ChatApp.ChatApplicationProject.dto.request.GroupChatRequest;
import com.ChatApp.ChatApplicationProject.dto.response.GroupChatResponse;
import com.ChatApp.ChatApplicationProject.entity.ChatModel.GroupChat;
import com.ChatApp.ChatApplicationProject.entity.ChatModel.GroupChatMember;
import com.ChatApp.ChatApplicationProject.repository.GroupChatMemberRepository;
import com.ChatApp.ChatApplicationProject.repository.GroupChatRepository;
import com.ChatApp.ChatApplicationProject.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class GroupChatService {
    GroupChatRepository groupChatRepository;
    UserRepository userRepository;
    GroupChatMemberRepository groupChatMemberRepository;

    public GroupChatResponse createGroupChat(GroupChatRequest request){
        //Neu co 2 nguoi thi khong phai isGroup con lon hon la group
        System.out.println(request.getMemberIds());
        boolean isGroup = request.getMemberIds().size()>1;

        if (!isGroup) {
            String userA = request.getMemberIds().get(0);
            String userB = request.getMemberIds().get(1);
            //Tim xem da co tin nhan giua hai nguoi chua
            //Tranh Front-end spam tao group tin nhan giua hai nguoi
            Optional<GroupChat> existing = groupChatRepository.findPrivateChatBetween(userA, userB);
            //Ton tai thi khong can tao group
            if (existing.isPresent()) {
                return GroupChatResponse.builder()
                        .id(existing.get().getId())
                        .isGroup(false)
                        .build();
            }
        }

        GroupChat groupChat = GroupChat.builder()
                .isGroup(isGroup)
                .groupName(request.getGroupName())
                .build();

        groupChatRepository.save(groupChat);

        List<GroupChatMember> members = request.getMemberIds().stream()
                .map(id -> GroupChatMember.builder()
                        .group(groupChat)
                        .user(userRepository.findById(id).orElseThrow())
                        .build())
                .toList();

        groupChatMemberRepository.saveAll(members);

        return GroupChatResponse.builder()
                .id(groupChat.getId())
                .isGroup(isGroup)
                .build();
    }
}
