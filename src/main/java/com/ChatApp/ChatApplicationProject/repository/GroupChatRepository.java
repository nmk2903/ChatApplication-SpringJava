package com.ChatApp.ChatApplicationProject.repository;

import com.ChatApp.ChatApplicationProject.entity.ChatModel.GroupChat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GroupChatRepository extends JpaRepository<GroupChat,String> {
    @Query("""
SELECT g FROM GroupChat g
JOIN g.members m1
WHERE g.isGroup = false
  AND EXISTS (
      SELECT 1 FROM GroupChatMember m2
      WHERE m2.group = g AND m2.user.id = :userId1
  )
  AND EXISTS (
      SELECT 1 FROM GroupChatMember m3
      WHERE m3.group = g AND m3.user.id = :userId2
  )
  AND SIZE(g.members) = 2
""")
    Optional<GroupChat> findPrivateChatBetween(@Param("userId1") String userId1, @Param("userId2") String userId2);

    @Query("""
    SELECT g FROM GroupChat g
    JOIN g.members m
    WHERE m.user.id = :userId
""")
    List<GroupChat> findGroupChatsByUserId(@Param("userId") String userId);

    @Query("""
    SELECT g FROM GroupChat g
    JOIN g.members m
    WHERE m.user.id = :userId
    ORDER BY g.lastMessageTime DESC
""")
    List<GroupChat> findGroupChatsByUserIdSorted(@Param("userId") String userId);


}
