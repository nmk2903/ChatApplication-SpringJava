package com.ChatApp.ChatApplicationProject.entity;

import com.ChatApp.ChatApplicationProject.entity.ChatModel.ChatMessage;
import com.ChatApp.ChatApplicationProject.entity.ChatModel.GroupChatMember;
import com.ChatApp.ChatApplicationProject.entity.PostModel.Post;
import com.ChatApp.ChatApplicationProject.enums.UserStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;
import java.util.Set;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Data
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String id;
    String username;
    String password;
    String fullName;

    @Enumerated(EnumType.STRING)
    private UserStatus status;

    //Set đảm bảo unique, list thì không
    @ManyToMany
    Set<Role> roles;

    //1 user gui nhieu tin nhan
    @OneToMany(mappedBy = "senderId", cascade = CascadeType.ALL)
    List<ChatMessage> messages;

    //1 user la thanh vien cua nhieu group
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    List<GroupChatMember> groupChatMembers;

    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL)
    List<Post> posts;

}
