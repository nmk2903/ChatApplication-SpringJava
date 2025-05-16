package com.ChatApp.ChatApplicationProject.repository;

import com.ChatApp.ChatApplicationProject.entity.ChatModel.GroupChatMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GroupChatMemberRepository extends JpaRepository<GroupChatMember,String> {
    List<GroupChatMember> findByGroup_Id(String groupId);

}
