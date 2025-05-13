package com.ChatApp.ChatApplicationProject.entity;

import com.ChatApp.ChatApplicationProject.entity.ChatModel.ChatMessage;
import com.ChatApp.ChatApplicationProject.entity.ChatModel.GroupChatMember;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Set;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String id;
    String username;
    String password;
    String fullName;
    String status;

    //Set đảm bảo unique, list thì không
    @ManyToMany
    Set<Role> roles;

    //1 user gui nhieu tin nhan
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    Set<ChatMessage> messages;

    //1 user la thanh vien cua nhieu group
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    Set<GroupChatMember> groupChatMembers;
}
