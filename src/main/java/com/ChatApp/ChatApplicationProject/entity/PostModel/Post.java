package com.ChatApp.ChatApplicationProject.entity.PostModel;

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
public class Post {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String id;
    @Column(nullable = true)
    String content;
    String image;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;

    @ManyToOne()
    @JoinColumn(name = "ownerId", nullable = false)
    User owner;
}
