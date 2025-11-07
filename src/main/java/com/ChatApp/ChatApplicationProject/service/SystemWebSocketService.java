package com.ChatApp.ChatApplicationProject.service;


import com.ChatApp.ChatApplicationProject.dto.response.UserSearchResponse;
import com.ChatApp.ChatApplicationProject.exception.AppException;
import com.ChatApp.ChatApplicationProject.exception.ErrorCode;
import com.ChatApp.ChatApplicationProject.mapper.UserMapper;
import com.ChatApp.ChatApplicationProject.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class SystemWebSocketService {

    SimpMessagingTemplate simpMessagingTemplate;
    UserRepository userRepository;
    UserMapper userMapper;

    //Gui den list user
    public void sendToUsers(List<UserSearchResponse> users, String destination, Object payload) {
        users.forEach(user -> {
            simpMessagingTemplate.convertAndSendToUser(user.getId(), destination, payload);
        });
    }

    //
    public void sendNotificationToUser(List<UserSearchResponse> users, String destination, Object payload) {
        users.forEach(user -> {
            simpMessagingTemplate.convertAndSendToUser(user.getId(), destination, payload);
        });
    }

    public void sendToUsersByUserIds(List<String> userIds, String destination, Object payload) {
        List<UserSearchResponse> users = userIds.stream()
                .map(id -> userRepository.findById(id)
                        .orElseThrow(() -> new AppException(ErrorCode.USER_KHONG_TON_TAI)))
                .map(userMapper::toUserSearchResponse)
                .toList();

        users.forEach(user -> {
            simpMessagingTemplate.convertAndSendToUser(
                    user.getId(),
                    destination,
                    payload
            );
        });
    }
}
