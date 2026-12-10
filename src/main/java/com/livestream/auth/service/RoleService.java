package com.livestream.auth.service;

import java.util.HashSet;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.livestream.auth.dto.request.RoleRequest;
import com.livestream.auth.dto.request.RoleUpdateRequest;
import com.livestream.auth.dto.response.RoleResponse;
import com.livestream.common.response.PageCustom;
import com.livestream.auth.entity.Role;
import com.livestream.common.exception.AppException;
import com.livestream.common.exception.ErrorCode;
import com.livestream.auth.mapper.RoleMapper;
import com.livestream.auth.repository.PermissionRepository;
import com.livestream.auth.repository.RoleRepository;
import com.livestream.common.utils.PaginationUtil;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RoleService {
    RoleRepository roleRepository;
    PermissionRepository permissionRepository;
    RoleMapper roleMapper;

    public RoleResponse create(RoleRequest request) {
        if(roleRepository.existsByName(request.getName()))
            throw new AppException(ErrorCode.ROLE_EXISTED);
        var role = roleMapper.toRole(request);

        var permissions = permissionRepository.findAllById(request.getPermissions());
        role.setPermissions(new HashSet<>(permissions));

        role = roleRepository.save(role);
        return roleMapper.toRoleResponse(role);
    }

    public List<RoleResponse> getAll(){
        return roleRepository.findAll()
                .stream()
                .map(roleMapper::toRoleResponse)
                .toList();
    }

    public List<RoleResponse> searchAll(String name, int pageNumber, int pageSize){
        Pageable pageable = PageRequest.of(pageNumber - 1, pageSize);
        return roleRepository.findByName(name, pageable)
                .stream()
                .map(roleMapper::toRoleResponse)
                .toList();
    }

    public PageCustom getPagination(int pageNumber, String name){
        Pageable pageable = PageRequest.of(pageNumber - 1, 30);
        Page<Role> page = roleRepository.findByName(name, pageable);
        return PaginationUtil.buildPageCustom(page, pageNumber);
    }

    public RoleResponse getRole(String name){
        return roleMapper.toRoleResponse(roleRepository.findById(name)
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_EXISTED)));
    }

    public RoleResponse updateRole(RoleUpdateRequest request, String name){
        Role role = roleRepository.findById(name)
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_EXISTED));
        roleMapper.updateRole(role, request);

        var permissions = permissionRepository.findAllById(request.getPermissions());
        role.setPermissions(new HashSet<>(permissions));

        return roleMapper.toRoleResponse(roleRepository.save(role));
    }

    public void delete(String name){
        roleRepository.deleteById(name);
    }
}
