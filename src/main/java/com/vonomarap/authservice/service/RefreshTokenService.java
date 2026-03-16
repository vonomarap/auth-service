package com.vonomarap.authservice.service;

import com.vonomarap.authservice.entity.AppUser;
import com.vonomarap.authservice.entity.RefreshToken;
import com.vonomarap.authservice.exception.ApiException;
import com.vonomarap.authservice.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${app.refresh-token.expiration}")
    private Duration refreshTokenExpiration;

    @Transactional
    public String rotateToken(AppUser user) {
        refreshTokenRepository.findAllByUserAndRevokedFalse(user)
                .forEach(token -> token.setRevoked(true));
        RefreshToken token = RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .user(user)
                .expiresAt(Instant.now().plus(refreshTokenExpiration))
                .revoked(false)
                .build();
        refreshTokenRepository.save(token);
        return token.getToken();
    }

    @Transactional(readOnly = true)
    public AppUser validate(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Refresh token is invalid"));
        if (refreshToken.isRevoked() || refreshToken.isExpired()) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Refresh token is expired or revoked");
        }
        return refreshToken.getUser();
    }

    @Transactional
    public void revoke(String token) {
        refreshTokenRepository.findByToken(token).ifPresent(value -> value.setRevoked(true));
    }
}
