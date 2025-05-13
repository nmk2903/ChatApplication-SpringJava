package com.ChatApp.ChatApplicationProject.service;

import com.ChatApp.ChatApplicationProject.dto.request.RoleRequest;
import com.ChatApp.ChatApplicationProject.dto.response.RoleResponse;
import com.ChatApp.ChatApplicationProject.mapper.RoleMapper;
import com.ChatApp.ChatApplicationProject.repository.PermissionRepository;
import com.ChatApp.ChatApplicationProject.repository.RoleRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RoleService {
    RoleRepository roleRepository;
    RoleMapper roleMapper;
    PermissionRepository permissionRepository;

    public RoleResponse create(RoleRequest request){
        var role = roleMapper.toRole(request);

        var permissions = permissionRepository.findAllById(request.getPermissions());
        role.setPermissions(new HashSet<>(permissions));

        role = roleRepository.save(role);

        System.out.println("permissions sau khi map: " + role.getPermissions());
        System.out.println("Role saved: " + role.getName());
        System.out.println("Permissions: " + role.getPermissions());
        return roleMapper.toRoleResponse(role);
    }

    public List<RoleResponse> getAllRole(){
        var roles = roleRepository.findAll();
        return roles.stream()
                .map(roleMapper::toRoleResponse)
                .toList();
    }

    public void delete(String role){
        roleRepository.deleteById(role);
    }
}
