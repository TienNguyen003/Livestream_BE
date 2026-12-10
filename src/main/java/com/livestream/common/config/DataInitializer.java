package com.livestream.common.config;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.livestream.auth.entity.Permission;
import com.livestream.auth.entity.Role;
import com.livestream.auth.repository.PermissionRepository;
import com.livestream.auth.repository.RoleRepository;
import com.livestream.user.entity.Users;
import com.livestream.user.repository.UserRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * Tạo dữ liệu khởi tạo: permission, role và tài khoản admin đầu tiên.
 * <p>
 * Bắt buộc vì {@code POST /api/users} yêu cầu quyền {@code USER_ADD}, nên không thể
 * tạo tài khoản đầu tiên qua API. Khối này giải quyết vòng lặp đó.
 * <p>
 * Tắt/tạo lại bằng cấu hình: {@code app.seed.enabled=false} trong application.yml.
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements ApplicationRunner {
    private static final String ADMIN_ROLE = "ADMIN";
    private static final String USER_ROLE = "USER";

    /** Tất cả permission đang được kiểm tra trong {@code @PreAuthorize}. */
    private static final Map<String, String> DEFAULT_PERMISSIONS = new LinkedHashMap<>() {{
        put("USER_ADD", "Thêm người dùng");
        put("USER_VIEW", "Xem danh sách người dùng");
        put("USER_EDIT", "Cập nhật người dùng");
        put("USER_DELETE", "Xoá người dùng");
        put("USER_RSPASS", "Đặt lại mật khẩu người dùng");
        put("USER_CPASS", "Đổi mật khẩu của chính mình");
    }};

    RoleRepository roleRepository;
    PermissionRepository permissionRepository;
    UserRepository userRepository;
    PasswordEncoder passwordEncoder;

    @Value("${app.seed.admin.username}")
    String adminUsername;

    @Value("${app.seed.admin.password}")
    String adminPassword;

    @Value("${app.seed.admin.email}")
    String adminEmail;

    public DataInitializer(RoleRepository roleRepository,
                           PermissionRepository permissionRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Set<Permission> permissions = seedPermissions();
        Role adminRole = seedRole(ADMIN_ROLE, "Quản trị viên hệ thống", permissions);
        seedRole(USER_ROLE, "Người dùng thông thường", Set.of());
        seedAdminUser(adminRole);

        log.info("Seed dữ liệu khởi tạo hoàn tất (role quản trị: {})", ADMIN_ROLE);
    }

    private Set<Permission> seedPermissions() {
        Set<Permission> permissions = new HashSet<>();

        DEFAULT_PERMISSIONS.forEach((name, des) -> {
            Permission permission = permissionRepository.findById(name)
                    .orElseGet(() -> permissionRepository.save(Permission.builder()
                            .name(name)
                            .des(des)
                            .build()));
            permissions.add(permission);
        });

        log.info("Đã đảm bảo {} permission", permissions.size());
        return permissions;
    }

    private Role seedRole(String name, String des, Set<Permission> permissions) {
        return roleRepository.findById(name)
                .map(existing -> {
                    // Gộp thêm permission mới nếu code đã bổ sung sau lần seed trước
                    Set<Permission> merged = new HashSet<>(existing.getPermissions());
                    merged.addAll(permissions);
                    if (!merged.equals(existing.getPermissions())) {
                        existing.setPermissions(merged);
                        roleRepository.save(existing);
                    }
                    return existing;
                })
                .orElseGet(() -> roleRepository.save(Role.builder()
                        .name(name)
                        .des(des)
                        .permissions(new HashSet<>(permissions))
                        .build()));
    }

    private void seedAdminUser(Role adminRole) {
        Users existing = userRepository.findByUsername(adminUsername).orElse(null);

        if (existing != null) {
            if (passwordEncoder.matches(adminPassword, existing.getPassword())) {
                log.info("Tài khoản admin '{}' đã tồn tại, bỏ qua", adminUsername);
                return;
            }
            // Hash trong DB không khớp mật khẩu cấu hình (vd: đổi app.seed.admin.password
            // sau lần seed đầu) -> đồng bộ lại để tài khoản luôn đăng nhập được.
            log.warn("Mật khẩu admin '{}' không khớp cấu hình, đang cập nhật lại", adminUsername);
            existing.setPassword(passwordEncoder.encode(adminPassword));
            existing.setRole(adminRole);
            existing.setStatus(1);
            userRepository.save(existing);
            return;
        }

        userRepository.save(Users.builder()
                .username(adminUsername)
                .password(passwordEncoder.encode(adminPassword))
                .email(adminEmail)
                .name("Quản trị viên")
                .status(1)
                .role(adminRole)
                .build());

        log.info("Đã tạo tài khoản admin '{}'", adminUsername);
    }
}