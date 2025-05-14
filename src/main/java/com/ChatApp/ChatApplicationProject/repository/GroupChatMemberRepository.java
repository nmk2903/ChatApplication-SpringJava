package com.ChatApp.ChatApplicationProject.repository;

import com.ChatApp.ChatApplicationProject.entity.ChatModel.GroupChatMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GroupChatMemberRepository extends JpaRepository<GroupChatMember,String> {

}
