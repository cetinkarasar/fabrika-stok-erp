package com.erp.fabrika.config;

import com.erp.fabrika.entity.Role;
import com.erp.fabrika.entity.RoleName;
import com.erp.fabrika.entity.User;
import com.erp.fabrika.repository.RoleRepository;
import com.erp.fabrika.repository.UserRepository;
import java.util.Optional;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class RoleAndAdminBootstrap implements ApplicationRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.bootstrap.admin-username}")
    private String adminUsername;

    @Value("${app.bootstrap.admin-password}")
    private String adminPassword;

    @Value("${app.bootstrap.sync-admin-password:false}")
    private boolean syncAdminPassword;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        for (RoleName roleName : RoleName.values()) {
            if (roleRepository.findByName(roleName).isEmpty()) {
                Role role = new Role();
                role.setName(roleName);
                roleRepository.save(role);
            }
        }
        String username = adminUsername.trim();
        Optional<User> existing = userRepository.findByUsername(username);
        if (existing.isEmpty()) {
            User admin = new User();
            admin.setUsername(username);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            Role adminRole = roleRepository
                    .findByName(RoleName.ADMIN)
                    .orElseThrow(() -> new IllegalStateException("ADMIN rolu bulunamadi."));
            admin.setRoles(Set.of(adminRole));
            userRepository.save(admin);
        } else if (syncAdminPassword) {
            User admin = existing.get();
            admin.setPassword(passwordEncoder.encode(adminPassword));
            userRepository.save(admin);
        }
    }
}
