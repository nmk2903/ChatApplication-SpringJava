package com.ChatApp.ChatApplicationProject.service;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class GroupChatMemberService {


//    public List<UserSearchResponse> getGroupChatMembers(String groupId) {
//        return List<UserSearchResponse> users = groupChatMemberRepository.findByGroup_Id(groupId)
//                .stream()
//                .map(userMapper.toUserSearchResponse(GroupChatMember::getUser))
//                .toList();
//    }
}
