package com.livestream.common.security;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.livestream.auth.dto.response.PermissionResponse;
import com.livestream.auth.dto.response.RoleResponse;
import com.livestream.auth.service.RoleService;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RequiredPermission {
    RoleService roleService;

    public boolean checkPermission(String permission) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated())
            return false;

        GrantedAuthority firstAuthority = authentication.getAuthorities().stream()
                .findFirst()
                .orElse(null);

        if (firstAuthority == null)
            return false;

        String role = firstAuthority.getAuthority().replace("ROLE_", "");
        if(role.equals("NHÂN")) role = "NHÂN VIÊN";
        RoleResponse roleResponse = roleService.getRole(role);
        Set<String> permissionNames = roleResponse.getPermissions().stream()
                .map(PermissionResponse::getName)
                .collect(Collectors.toSet());
        return permissionNames.contains(permission);
    }
}
