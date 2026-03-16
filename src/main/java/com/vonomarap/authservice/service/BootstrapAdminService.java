package com.vonomarap.authservice.service;

import com.vonomarap.authservice.entity.AppUser;
import com.vonomarap.authservice.entity.Role;
import com.vonomarap.authservice.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
public class BootstrapAdminService implements CommandLineRunner {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.bootstrap-admin.email:}")
    private String email;

    @Value("${app.bootstrap-admin.full-name:Portfolio Admin}")
    private String fullName;

    @Value("${app.bootstrap-admin.password:}")
    private String password;

    @Override
    public void run(String... args) {
        if (!StringUtils.hasText(email) || !StringUtils.hasText(password)) {
            return;
        }
        userRepository.findByEmailIgnoreCase(email).orElseGet(() -> userRepository.save(AppUser.builder()
                .email(email.trim().toLowerCase())
                .fullName(fullName)
                .passwordHash(passwordEncoder.encode(password))
                .role(Role.ROLE_ADMIN)
                .build()));
    }
}
