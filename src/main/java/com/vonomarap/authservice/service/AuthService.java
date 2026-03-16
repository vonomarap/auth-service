package com.vonomarap.authservice.service;

import com.vonomarap.authservice.dto.*;
import com.vonomarap.authservice.entity.AppUser;
import com.vonomarap.authservice.entity.Role;
import com.vonomarap.authservice.exception.ApiException;
import com.vonomarap.authservice.repository.AppUserRepository;
import com.vonomarap.authservice.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Email is already registered");
        }

        AppUser user = userRepository.save(AppUser.builder()
                .fullName(request.fullName().trim())
                .email(request.email().trim().toLowerCase())
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(Role.ROLE_USER)
                .build());

        return issueTokens(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        AppUser user = userRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        return issueTokens(user);
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        AppUser user = refreshTokenService.validate(request.refreshToken());
        refreshTokenService.revoke(request.refreshToken());
        return issueTokens(user);
    }

    @Transactional(readOnly = true)
    public UserResponse currentUser(UserPrincipal principal) {
        return toUserResponse(userRepository.findById(principal.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found")));
    }

    @Transactional(readOnly = true)
    public java.util.List<UserResponse> allUsers() {
        return userRepository.findAll().stream().map(this::toUserResponse).toList();
    }

    private AuthResponse issueTokens(AppUser user) {
        UserPrincipal principal = new UserPrincipal(user);
        return new AuthResponse(
                jwtService.generateAccessToken(principal),
                refreshTokenService.rotateToken(user),
                "Bearer",
                jwtService.getAccessTokenExpirationSeconds(),
                toUserResponse(user)
        );
    }

    private UserResponse toUserResponse(AppUser user) {
        return new UserResponse(user.getId(), user.getFullName(), user.getEmail(), user.getRole());
    }
}
