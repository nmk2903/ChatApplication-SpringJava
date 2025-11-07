package com.ChatApp.ChatApplicationProject.entity.ChatModel;

import com.ChatApp.ChatApplicationProject.entity.User;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class ChatMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String id;
    String content;
    LocalDateTime sentAt;

    //1 tin nhan thuoc ve 1 group chat
    @ManyToOne()
    @JoinColumn(name = "group_id")
    GroupChat groupChat;

    //1 tin nhan thuoc ve 1 user
    @ManyToOne()
    @JoinColumn(name = "sender_id")
    User senderId;


}
