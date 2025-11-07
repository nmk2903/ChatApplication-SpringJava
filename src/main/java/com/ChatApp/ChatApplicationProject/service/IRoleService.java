package com.ChatApp.ChatApplicationProject.service;


import com.ChatApp.ChatApplicationProject.dto.request.AddRoleRequest;
import com.ChatApp.ChatApplicationProject.dto.request.RoleRequest;
import com.ChatApp.ChatApplicationProject.dto.response.RoleResponse;
import com.ChatApp.ChatApplicationProject.dto.response.RoleResponseWithUserId;
import com.ChatApp.ChatApplicationProject.entity.Role;
import com.ChatApp.ChatApplicationProject.entity.User;
import com.ChatApp.ChatApplicationProject.exception.AppException;
import com.ChatApp.ChatApplicationProject.exception.ErrorCode;
import com.ChatApp.ChatApplicationProject.mapper.RoleMapper;
import com.ChatApp.ChatApplicationProject.repository.PermissionRepository;
import com.ChatApp.ChatApplicationProject.repository.RoleRepository;
import com.ChatApp.ChatApplicationProject.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

public interface IRoleService {
    @PreAuthorize("hasRole('ADMIN')")
    public RoleResponse create(RoleRequest request);
    @PreAuthorize("hasRole('ADMIN')")
    public List<RoleResponse> getAllRole();
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(String role);
    @PreAuthorize("hasRole('ADMIN')")
    public RoleResponse update(RoleRequest request);
    @PreAuthorize("hasRole('ADMIN')")
    public RoleResponseWithUserId addRoleToUser(AddRoleRequest request);
    @PreAuthorize("hasRole('ADMIN')")
    public RoleResponseWithUserId removeRoleFromUser(AddRoleRequest request);
}

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
class RoleService implements IRoleService {
    RoleRepository roleRepository;
    RoleMapper roleMapper;
    PermissionRepository permissionRepository;
    UserRepository userRepository;

    public RoleResponse create(RoleRequest request) {
        var role = roleMapper.toRole(request);

        var permissions = permissionRepository.findAllById(request.getPermissions());
        role.setPermissions(new HashSet<>(permissions));

        role = roleRepository.save(role);

        System.out.println("permissions sau khi map: " + role.getPermissions());
        System.out.println("Role saved: " + role.getName());
        System.out.println("Permissions: " + role.getPermissions());
        return roleMapper.toRoleResponse(role);
    }

    public List<RoleResponse> getAllRole() {
        var roles = roleRepository.findAll();
        return roles.stream()
                .map(roleMapper::toRoleResponse)
                .toList();
    }

    public void delete(String role) {
        roleRepository.deleteById(role);
    }

    public RoleResponse update(RoleRequest request) {
        Role role = roleRepository.findById(request.getName()).orElseThrow();

        role.setDescription(request.getDescription());

        var permissions = permissionRepository.findAllById(request.getPermissions());
        role.setPermissions(new HashSet<>(permissions));

        return roleMapper.toRoleResponse(roleRepository.save(role));
    }

    public RoleResponseWithUserId addRoleToUser(AddRoleRequest request) {
        User u = userRepository.findById(request.getUserId()).orElseThrow(()->new AppException(ErrorCode.USER_KHONG_TON_TAI));
        for (String role : request.getRoles()) {
            Role r = roleRepository.findById(role).orElseThrow();
            u.getRoles().add(r);
        }
        userRepository.save(u);

        return RoleResponseWithUserId.builder()
                .userId(u.getId())
                .username(u.getUsername())
                .roles(u.getRoles().stream().map(roleMapper::toRoleResponse).collect(Collectors.toSet()))
                .build();
    }

    public RoleResponseWithUserId removeRoleFromUser(AddRoleRequest request) {
        User u = userRepository.findById(request.getUserId()).orElseThrow(()->new AppException(ErrorCode.USER_KHONG_TON_TAI));
        for (String role : request.getRoles()) {
            Role r = roleRepository.findById(role).orElseThrow(()->new AppException(ErrorCode.ROLE_KHONG_TON_TAI));
            u.getRoles().remove(r);
        }
        userRepository.save(u);

        return RoleResponseWithUserId.builder()
                .userId(u.getId())
                .username(u.getUsername())
                .roles(u.getRoles().stream().map(roleMapper::toRoleResponse).collect(Collectors.toSet()))
                .build();
    }
}