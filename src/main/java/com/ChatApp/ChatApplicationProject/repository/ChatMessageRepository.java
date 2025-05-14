package com.ChatApp.ChatApplicationProject.repository;

import com.ChatApp.ChatApplicationProject.entity.ChatModel.ChatMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage,String> {
    Page<ChatMessage> findByGroupChatIdOrderBySentAtDesc(String groupId, Pageable pageable);
}
