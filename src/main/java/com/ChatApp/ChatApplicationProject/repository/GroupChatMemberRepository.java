package com.ChatApp.ChatApplicationProject.repository;

import com.ChatApp.ChatApplicationProject.entity.ChatModel.GroupChatMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GroupChatMemberRepository extends JpaRepository<GroupChatMember,String> {
    //Trong database la group_id
    List<GroupChatMember> findByGroup_Id(String groupId);
    Optional<GroupChatMember> findByGroupIdAndUserId(String groupId, String userId);


}
