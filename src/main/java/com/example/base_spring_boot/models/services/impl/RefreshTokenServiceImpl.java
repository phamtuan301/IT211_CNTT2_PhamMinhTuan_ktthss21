package com.example.base_spring_boot.models.services.impl;

import com.example.base_spring_boot.exceptions.HttpBadRequestException;
import com.example.base_spring_boot.models.entities.RefreshToken;
import com.example.base_spring_boot.models.entities.User;
import com.example.base_spring_boot.models.repositories.IUserRepository;
import com.example.base_spring_boot.models.repositories.RefreshTokenRepository;
import com.example.base_spring_boot.models.services.IRefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl
        implements IRefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final IUserRepository userRepository;

    private final Long REFRESH_EXPIRED =
            7 * 24 * 60 * 60L;

    @Override
    public RefreshToken createRefreshToken(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new HttpBadRequestException("User not found"));

        RefreshToken refreshToken =
                RefreshToken.builder()
                        .user(user)
                        .token(UUID.randomUUID().toString())
                        .expiryDate(
                                Instant.now().plusSeconds(REFRESH_EXPIRED)
                        )
                        .revoked(false)
                        .build();

        return refreshTokenRepository.save(refreshToken);
    }

    @Override
    public RefreshToken verifyExpiration(
            RefreshToken token) {

        if (token.getExpiryDate().isBefore(Instant.now())) {

            refreshTokenRepository.delete(token);

            throw new HttpBadRequestException(
                    "Refresh token was expired");
        }

        if (Boolean.TRUE.equals(token.getRevoked())) {

            throw new HttpBadRequestException(
                    "Refresh token revoked");
        }

        return token;
    }

    @Override
    public void revokeAllUserTokens(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new HttpBadRequestException("User not found"));

        refreshTokenRepository.deleteByUser(user);
    }
}