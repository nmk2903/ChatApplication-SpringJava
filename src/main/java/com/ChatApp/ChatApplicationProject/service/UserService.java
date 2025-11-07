package com.ChatApp.ChatApplicationProject.service;

import com.ChatApp.ChatApplicationProject.dto.request.UserCreateRequest;
import com.ChatApp.ChatApplicationProject.dto.request.UserUpdateRequest;
import com.ChatApp.ChatApplicationProject.dto.response.UserResponse;
import com.ChatApp.ChatApplicationProject.dto.response.UserSearchResponse;
import com.ChatApp.ChatApplicationProject.entity.Role;
import com.ChatApp.ChatApplicationProject.entity.User;
import com.ChatApp.ChatApplicationProject.enums.RoleEnum;
import com.ChatApp.ChatApplicationProject.enums.UserStatus;
import com.ChatApp.ChatApplicationProject.exception.AppException;
import com.ChatApp.ChatApplicationProject.exception.ErrorCode;
import com.ChatApp.ChatApplicationProject.mapper.UserMapper;
import com.ChatApp.ChatApplicationProject.repository.RoleRepository;
import com.ChatApp.ChatApplicationProject.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class UserService {
    UserRepository userRepository;
    UserMapper userMapper;
    PasswordEncoder passwordEncoder;
    RoleRepository roleRepository;
    AuthService authService;

    //Tạo user
    public UserResponse createUser(UserCreateRequest request) {
        if (userRepository.existsByUsername(request.getUsername()))
            throw new AppException(ErrorCode.USER_DA_TON_TAI);

        User u = userMapper.toUser(request);
        u.setPassword(passwordEncoder.encode(u.getPassword()));

        Role userRole = roleRepository.findByName(RoleEnum.USER.name());

        u.setStatus(UserStatus.ONLINE);
        u.setRoles(Set.of(userRole));

        var token = authService.generateToken(u);

        return userMapper.toUserResponse(userRepository.save(u));
    }

    //Update user
    public UserResponse updateUser(String id, UserUpdateRequest request) {
        User u = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy User"));
        userMapper.updateUser(u, request);
        u.setPassword(passwordEncoder.encode(u.getPassword()));

        var role = roleRepository.findAllById(request.getRoles());
        u.setRoles(new HashSet<>(role));

        return userMapper.toUserResponse(userRepository.save(u));
    }

    public void deleteUser(String id) {
        userRepository.deleteById(id);
    }

    //Spring tự tạo proxy để kiểm tra Role Admin
    //PRE: Kiểm tra trước khi Method thực hiện
    @PreAuthorize("hasRole('ADMIN')")
    //@PreAuthorize("hasAuthority('CREATE_POST')")
    public List<UserResponse> getUsers() {
        return userRepository.findAll().stream()
                .map(userMapper::toUserResponse).toList();
    }

//    //POST: Kiểm tra sau khi Method thực hiện
//    @PostAuthorize("returnObject.username == authentication.name")
//    public UserResponse getUserById(String id) {
//        return userMapper.toUserResponse(userRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Không tìm thấy User")));
//    }

    public UserSearchResponse getUserById(String id) {
        return userMapper.toUserSearchResponse(userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy User")));
    }

    public UserSearchResponse userDisconnected(String id) {
        var u = userRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.USER_KHONG_TON_TAI));
        u.setStatus(UserStatus.OFFLINE);
        return userMapper.toUserSearchResponse(userRepository.save(u));
    }

    //Spring Sec: Khi mot request dang nhap thanh cong, thong tin se duoc luu tru trong SecurityContextHolder
    public UserResponse getInfo() {
        var context = SecurityContextHolder.getContext();
        String id = context.getAuthentication().getName();

        User u = userRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.USER_KHONG_TON_TAI));

        return userMapper.toUserResponse(u);
    }

    //Search user
    public List<UserSearchResponse> searchUsers(String fullName) {
        var users = userRepository.findByFullNameContainingIgnoreCase(fullName);
        return users.stream().map(userMapper::toUserSearchResponse).toList();
    }

    //Get online user
    public List<UserSearchResponse> getOnlineUsers() {
        var users = userRepository.findByStatus(UserStatus.ONLINE);
        return users.stream().map(userMapper::toUserSearchResponse).toList();
    }
}
