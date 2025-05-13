package com.ChatApp.ChatApplicationProject.entity.ChatModel;

import com.ChatApp.ChatApplicationProject.entity.User;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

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
    String senderId;
    String content;

    //1 tin nhan thuoc ve 1 group chat
    @ManyToOne
    @JoinColumn(name = "group_id")
    GroupChat groupChat;

    //1 tin nhan thuoc ve 1 user
    @ManyToOne
    @JoinColumn(name = "user_id")
    User user;
}
