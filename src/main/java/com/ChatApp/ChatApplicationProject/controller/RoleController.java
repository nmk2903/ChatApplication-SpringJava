package com.ChatApp.ChatApplicationProject.controller;

import com.ChatApp.ChatApplicationProject.dto.request.AddRoleRequest;
import com.ChatApp.ChatApplicationProject.dto.request.RoleRequest;
import com.ChatApp.ChatApplicationProject.dto.response.ApiResponse;
import com.ChatApp.ChatApplicationProject.dto.response.RoleResponse;
import com.ChatApp.ChatApplicationProject.dto.response.RoleResponseWithUserId;
import com.ChatApp.ChatApplicationProject.service.IRoleService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Configuration
@RestController
@RequestMapping("/roles")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RoleController {
    IRoleService roleService;

    @PostMapping
    ApiResponse<RoleResponse>create(@RequestBody RoleRequest roleRequest){
        return ApiResponse.<RoleResponse>builder()
                .code(1000)
                .result(roleService.create(roleRequest))
                .build();
    }

    @GetMapping
    ApiResponse<List<RoleResponse>> getAllPermission(){
        return ApiResponse.<List<RoleResponse>>builder()
                .result(roleService.getAllRole())
                .build();
    }

    @DeleteMapping("/{role}")
    ApiResponse<Void> delete(@PathVariable String role){
        roleService.delete(role);
        return ApiResponse.<Void>builder().build();
    }

    @PutMapping()
    ApiResponse<RoleResponse> updateRole( @RequestBody RoleRequest request) {
        return ApiResponse.<RoleResponse>builder()
                .result(roleService.update(request))
                .build();
    }

    @PutMapping("/add-role-to-user")
    ApiResponse<RoleResponseWithUserId> addRoleToUser(@RequestBody AddRoleRequest request) {
        return ApiResponse.<RoleResponseWithUserId>builder()
                .result(roleService.addRoleToUser(request))
                .build();
    }

    @PutMapping("/remove-role-from-user")
    ApiResponse<RoleResponseWithUserId> removeRoleFromUser(@RequestBody AddRoleRequest request) {
        return ApiResponse.<RoleResponseWithUserId>builder()
                .result(roleService.removeRoleFromUser(request))
                .build();
    }
}
