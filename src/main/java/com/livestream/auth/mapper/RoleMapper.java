package com.livestream.auth.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.livestream.auth.dto.request.RoleRequest;
import com.livestream.auth.dto.request.RoleUpdateRequest;
import com.livestream.auth.dto.response.RoleResponse;
import com.livestream.auth.entity.Role;

@Mapper(componentModel = "spring")
public interface RoleMapper {
    @Mapping(target = "permissions", ignore = true)
    Role toRole(RoleRequest request);

    RoleResponse toRoleResponse(Role role);

    @Mapping(target = "permissions", ignore = true)
    @Mapping(target = "name", ignore = true)
    void updateRole(@MappingTarget Role role, RoleUpdateRequest request);
}
