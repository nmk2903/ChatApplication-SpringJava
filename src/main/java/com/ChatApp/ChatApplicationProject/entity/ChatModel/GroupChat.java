package com.ChatApp.ChatApplicationProject.entity.ChatModel;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.CreatedDate;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class GroupChat {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String id;
    String groupName;
    boolean isGroup;

    @CreatedDate
    LocalDateTime createdDate;
    //1 group chat co nhieu tin nhan, cascade se giup khi xoa group chat thi xoa message trong group chat
    @OneToMany(mappedBy = "groupChat", cascade = CascadeType.ALL)
    Set<ChatMessage> messages;

    //1 group chat co nhieu thanh vien
    @OneToMany(mappedBy = "group", cascade = CascadeType.ALL)
    Set<GroupChatMember> members;
}
