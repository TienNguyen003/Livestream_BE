package com.livestream.auth.mapper;

import com.livestream.auth.entity.Permission;
import com.livestream.auth.dto.request.PermissionRequest;
import com.livestream.auth.dto.response.PermissionResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PermissionMapper {
    Permission toPermission(PermissionRequest permissionRequest);

    PermissionResponse toPermissionResponse(Permission permission);
}
