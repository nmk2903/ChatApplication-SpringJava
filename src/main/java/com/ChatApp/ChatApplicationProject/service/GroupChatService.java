package com.ChatApp.ChatApplicationProject.service;

import com.ChatApp.ChatApplicationProject.dto.request.GroupChatMemberRequest;
import com.ChatApp.ChatApplicationProject.dto.request.GroupChatRequest;
import com.ChatApp.ChatApplicationProject.dto.response.ChatMessageResponse;
import com.ChatApp.ChatApplicationProject.dto.response.GroupChatResponse;
import com.ChatApp.ChatApplicationProject.dto.response.GroupChatUpdateResponse;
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
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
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
    SystemWebSocketService systemWebSocketService;


    public GroupChatResponse createGroupChat(GroupChatRequest request) {
        //Neu co 2 nguoi thi khong phai isGroup con lon hon la group
        boolean isGroup = request.getMemberIds().size() > 2;

        if (!isGroup) {
            String userA = request.getMemberIds().get(0);
            String userB = request.getMemberIds().get(1);
            //Tim xem da co tin nhan giua hai nguoi chua
            //Tranh Front-end spam tao group tin nhan giua hai
            //Ton tai thi khong can tao group

            Optional<GroupChat> existing = groupChatRepository.findPrivateChatBetween(userA, userB);
            if (existing.isPresent()) {
                GroupChat chat = existing.get();
                List<UserSearchResponse> userResponses = chat.getMembers().stream()
                        .map(m -> {
                            User u = m.getUser();
                            return UserSearchResponse.builder()
                                    .id(u.getId())
                                    .username(u.getUsername())
                                    .fullName(u.getFullName())
                                    .status(u.getStatus())
                                    .build();
                        }).toList();
                return GroupChatResponse.builder()
                        .id(chat.getId())
                        .isGroup(chat.isGroup())
                        .name(chat.getGroupName())
                        .members(userResponses)
                        .build();
            }
        }

        LocalDateTime time = LocalDateTime.now().withNano(0);

        //Tin nhan 1-1 chua co thi tao group luon
        //Tin nhan group thi khong gioi han luot tao
        GroupChat groupChat = GroupChat.builder()
                .isGroup(isGroup)
                .groupName(request.getGroupName())
                .createdDate(LocalDateTime.now().withNano(0))
                .lastMessageTime(time)
                .build();

        groupChatRepository.save(groupChat);

        //Luu trong group_chat_member
        List<GroupChatMember> members = request.getMemberIds().stream()
                .map(id -> GroupChatMember.builder()
                        .group(groupChat)
                        .user(userRepository.findById(id).orElseThrow())
                        .build())
                .toList();

        groupChatMemberRepository.saveAll(members);

        //Tao tin nhan thong bao dau tien
        User user = userRepository.findById(request.getMemberIds().get(0))
                .orElseThrow(() -> new AppException(ErrorCode.USER_KHONG_TON_TAI));

        ChatMessage chatMessage = ChatMessage.builder()
                .content(user.getUsername() + " là người tạo Group")
                .senderId(user)
                .groupChat(groupChat)
                .sentAt(time)
                .build();

        chatMessageRepository.save(chatMessage);

        //Tra ve thong tin user co trong group do
        List<UserSearchResponse> userResponses = members.stream()
                .map(m -> {
                    User u = m.getUser();
                    return UserSearchResponse.builder()
                            .id(u.getId())
                            .username(u.getUsername())
                            .fullName(u.getFullName())
                            .status(u.getStatus())
                            .build();
                }).toList();

        GroupChatResponse response = GroupChatResponse.builder()
                .id(groupChat.getId())
                .isGroup(groupChat.isGroup())
                .name(groupChat.getGroupName())
                .lastMessage(ChatMessageResponse.builder()
                        .id(chatMessage.getId())
                        .content(chatMessage.getContent())
                        .sentAt(chatMessage.getSentAt())
                        .username(chatMessage.getSenderId().getUsername())
                        .build())
                .members(userResponses)
                .build();


        //Gui thong bao den nhung nguoi vua duoc tao group
        systemWebSocketService.sendToUsers(response.getMembers(), "/queue/group", response);

        //Tra ve group chat
        return response;
    }

    //Ham nay dung de hien tin nhan khi FE truy cap va message.html
    public List<GroupChatResponse> findGroupChatsByUserId() {
        var context = SecurityContextHolder.getContext();
        String userId = context.getAuthentication().getName();

        List<GroupChat> groupChats = groupChatRepository.findGroupChatsByUserIdSorted(userId);
        List<GroupChatResponse> responses = new ArrayList<>();

        for (GroupChat groupChat : groupChats) {

            GroupChatResponse response = GroupChatResponse.builder()
                    .id(groupChat.getId())
                    .name(groupChat.getGroupName())
                    .isGroup(groupChat.isGroup())
                    .createdDate(groupChat.getCreatedDate())
                    .build();

            //Lay tin nhan gan nhat
            Page<ChatMessage> message = chatMessageRepository
                    .findByGroupChatIdOrderBySentAtDesc(
                            groupChat.getId(),
                            PageRequest.of(0, 1)
                    );

            if (!message.isEmpty()) {
                ChatMessage lastMessage = message.getContent().get(0);
                response.setLastMessage(ChatMessageResponse.builder()
                        .id(lastMessage.getId())
                        .content(lastMessage.getContent())
                        .sentAt(lastMessage.getSentAt())
                        .username(lastMessage.getSenderId().getUsername())
                        .build());
            }

            //Lay danh sach nguoi dung co trong group, de biet khong groupname thi lay ten cua nguoi dung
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


//        //Sap xep dua trên tin nhắn gần nhất
//        responses.sort((a, b) -> {
//            if (a.getLastMessage() == null) return 1;
//            if (b.getLastMessage() == null) return -1;
//            return b.getLastMessage().getSentAt().compareTo(a.getLastMessage().getSentAt());
//        });

        return responses;
    }

    @Transactional
    public void delete(String groupChatId) {
        GroupChat group = groupChatRepository.findById(groupChatId)
                .orElseThrow(() -> new AppException(ErrorCode.GROUP_KHONG_TON_TAI));

        if (!group.isGroup()) {
            throw new AppException(ErrorCode.KHONG_PHAI_GROUP_CHAT);
        }

        var context = SecurityContextHolder.getContext();
        String id = context.getAuthentication().getName();
        checkIsMember(group,id);
        GroupChat groupChat = groupChatRepository.findById(groupChatId)
                .orElseThrow(() -> new AppException(ErrorCode.GROUP_KHONG_TON_TAI));
        groupChatRepository.delete(groupChat);
    }

    public GroupChatUpdateResponse removeUserFromGroup(String groupId, String userId) {
        GroupChat group = groupChatRepository.findById(groupId)
                .orElseThrow(() -> new AppException(ErrorCode.GROUP_KHONG_TON_TAI));

        if (!group.isGroup()) {
            throw new AppException(ErrorCode.KHONG_PHAI_GROUP_CHAT);
        }

        var context = SecurityContextHolder.getContext();
        String id = context.getAuthentication().getName();
        checkIsMember(group,id);

        GroupChatMember groupChatMember = group.getMembers().stream()
                .filter(m -> m.getUser().getId().equals(userId))
                .findFirst().orElseThrow(()-> new AppException(ErrorCode.GROUP_KHONG_TON_TAI));

        group.getMembers().remove(groupChatMember);

        groupChatRepository.save(group);
        return groupChatMapper.toGroupChatUpdateResponse(group);
    }

    public GroupChatUpdateResponse addUsersToGroup(String groupId, GroupChatMemberRequest request) {
        GroupChat group = groupChatRepository.findById(groupId)
                .orElseThrow(() -> new AppException(ErrorCode.GROUP_KHONG_TON_TAI));

        if (!group.isGroup()) {
            throw new AppException(ErrorCode.KHONG_PHAI_GROUP_CHAT);
        }

        var context = SecurityContextHolder.getContext();
        String id = context.getAuthentication().getName();
        checkIsMember(group,id);

        //Lấy tất cả user trong group để kiểm tra xem request có trùng không
        //**Hướng phát triển: Thiết kế search member để add vô group thì không trả về member đã có trong group --> có thể bỏ phần kiểm tra này
        Set<String> userTrongGroup = group.getMembers().stream()
                .map(m -> m.getUser().getId())
                .collect(Collectors.toSet());

        List<GroupChatMember> flag = new ArrayList<>();
        for (String userId : request.getMemberIds()) {
            if (!userTrongGroup.contains(userId)) {
                User u = userRepository.findById(userId).orElseThrow(() -> new AppException(ErrorCode.USER_KHONG_TON_TAI));
                GroupChatMember grm = GroupChatMember.builder()
                        .group(group)
                        .user(u)
                        .build();
                flag.add(grm);
                group.getMembers().add(grm);
            }
        }

        if (!flag.isEmpty()) {
            groupChatMemberRepository.saveAll(flag);
        }
        GroupChatUpdateResponse response = groupChatMapper.toGroupChatUpdateResponse(groupChatRepository.save(group));
        systemWebSocketService.sendToUsersByUserIds(request.getMemberIds(),"/queue/group",response);
        return response;
    }

    private void checkIsMember(GroupChat group, String userId) {
        boolean isMember = group.getMembers().stream()
                .anyMatch(m -> m.getUser().getId().equals(userId));
        if (!isMember) {
            throw new AppException(ErrorCode.USER_KHONG_CO_QUYEN);
        }
    }
}
