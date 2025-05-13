package com.ChatApp.ChatApplicationProject.controller;

import com.ChatApp.ChatApplicationProject.dto.response.ApiResponse;
import com.ChatApp.ChatApplicationProject.dto.request.UserCreateRequest;
import com.ChatApp.ChatApplicationProject.dto.request.UserUpdateRequest;
import com.ChatApp.ChatApplicationProject.dto.response.UserResponse;
import com.ChatApp.ChatApplicationProject.service.UserService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserController {

    UserService userService;

    @PostMapping
    ApiResponse<UserResponse> createUser(@RequestBody @Valid UserCreateRequest request) {
        ApiResponse<UserResponse> response = new ApiResponse<>();

        response.setResult(userService.createUser(request));

        return response;
    }

    //Get All User
    @GetMapping
    ApiResponse<List<UserResponse>> getUsers() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        log.info(auth.getName());
        return ApiResponse.<List<UserResponse>>builder()
                .result(userService.getUsers())
                .build();
    }

    //Get User by Id
    @GetMapping("/{id}")
    ApiResponse<UserResponse> getUserById(@PathVariable("id") String userId) {
        return ApiResponse.<UserResponse>builder()
                .result(userService.getUserById(userId))
                .build();
    }

    //Get Info User
    @GetMapping("/info")
    ApiResponse<UserResponse> getInfo() {
        log.info(">>> Called GET /users/info in controller");
        System.out.println("=== Vô controller rồi nè ===");
        return ApiResponse.<UserResponse>builder()
                .result(userService.getInfo())
                .build();
    }

    //Update
    @PutMapping("/{id}")
    UserResponse updateUser(@PathVariable("id") String userId, @RequestBody UserUpdateRequest request) {
        return userService.updateUser(userId, request);
    }

    //Delete
    @DeleteMapping("/{id}")
    String deleteUser(@PathVariable("id") String userId) {
        userService.deleteUser(userId);
        return "Đã xóa user";
    }
}
