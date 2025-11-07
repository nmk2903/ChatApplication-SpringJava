package com.ChatApp.ChatApplicationProject.service;

import com.ChatApp.ChatApplicationProject.dto.request.PermissionRequest;
import com.ChatApp.ChatApplicationProject.dto.response.PermissionResponse;
import com.ChatApp.ChatApplicationProject.entity.Permission;
import com.ChatApp.ChatApplicationProject.mapper.PermissionMapper;
import com.ChatApp.ChatApplicationProject.repository.PermissionRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.List;

public interface IPermissionService  {
    public PermissionResponse create(PermissionRequest request);
    public List<PermissionResponse>getAllPermissions();
    public void delete(String name);
}

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
class PermissionService implements IPermissionService {
    PermissionRepository permissionRepository;
    PermissionMapper permissionMapper;

    public PermissionResponse create(PermissionRequest request) {
       Permission permission  = permissionMapper.toPermission(request);
       return permissionMapper.toPermissionResponse(permissionRepository.save(permission));
    }

    public List<PermissionResponse>getAllPermissions() {
        var permission = permissionRepository.findAll();
        return permission.stream().map(permissionMapper::toPermissionResponse).toList();
    }

    public void delete(String name) {
        permissionRepository.deleteById(name);
    }
}
