package com.ChatApp.ChatApplicationProject.service;

import com.ChatApp.ChatApplicationProject.dto.response.UserSearchResponse;
import com.ChatApp.ChatApplicationProject.entity.ChatModel.GroupChatMember;
import com.ChatApp.ChatApplicationProject.mapper.UserMapper;
import com.ChatApp.ChatApplicationProject.repository.GroupChatMemberRepository;
import com.ChatApp.ChatApplicationProject.repository.GroupChatRepository;
import com.ChatApp.ChatApplicationProject.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class GroupChatMemberService {

    GroupChatMemberRepository groupChatMemberRepository;
    GroupChatRepository groupChatRepository;
    UserRepository  userRepository;
    UserMapper  userMapper;

    public List<UserSearchResponse> getMembersOfGroup(String groupId){
        List<GroupChatMember> members = groupChatMemberRepository.findByGroup_Id(groupId);
        return members.stream()
                .map(member -> userMapper.toUserSearchResponse(member.getUser()))
                .toList();
    }

//    public void removeUserFromGroupChat(String groupId, String userId) {
//        GroupChatMember groupChatMember = groupChatMemberRepository
//                .findByGroupIdAndUserId(groupId, userId)
//                .orElseThrow();
//        groupChatMemberRepository.delete(groupChatMember);
//    }
}
