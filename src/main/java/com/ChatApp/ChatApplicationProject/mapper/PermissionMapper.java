package com.ChatApp.ChatApplicationProject.mapper;

import com.ChatApp.ChatApplicationProject.dto.request.PermissionRequest;
import com.ChatApp.ChatApplicationProject.dto.response.PermissionResponse;
import com.ChatApp.ChatApplicationProject.entity.Permission;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PermissionMapper {
    Permission toPermission(PermissionRequest request);
    PermissionResponse toPermissionResponse(Permission permission);
}
