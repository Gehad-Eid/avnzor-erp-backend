package com.avenzur.erp.iam.application;

import com.avenzur.erp.core.TenantContext;
import com.avenzur.erp.iam.api.dto.LoginRequest;
import com.avenzur.erp.iam.api.dto.LoginResponse;
import com.avenzur.erp.iam.api.dto.TokenRefreshResponse;
import com.avenzur.erp.iam.domain.model.User;
import com.avenzur.erp.iam.domain.repository.UserRepository;
import com.avenzur.erp.iam.infrastructure.security.JwtProvider;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final RefreshTokenService refreshTokenService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtProvider jwtProvider,
                       RefreshTokenService refreshTokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtProvider = jwtProvider;
        this.refreshTokenService = refreshTokenService;
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsernameAndDeletedFalse(request.username())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        if (!user.isActive()) {
            throw new BadCredentialsException("Account is disabled");
        }

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        String tenantDbName = TenantContext.getCurrentTenant();
        String accessToken = jwtProvider.generateAccessToken(user.getId(), user.getUsername(), tenantDbName);
        RefreshTokenService.TokenPair refreshToken = refreshTokenService.createForLogin(user.getId());

        return new LoginResponse(
                accessToken,
                refreshToken.rawToken(),
                refreshToken.expiresAt(),
                user.getId(),
                user.getUsername(),
                user.getFullName()
        );
    }

    @Transactional
    public TokenRefreshResponse refresh(String rawRefreshToken) {
        RefreshTokenService.TokenPair newRefresh = refreshTokenService.rotate(rawRefreshToken);

        User user = userRepository.findByIdAndDeletedFalse(newRefresh.userId())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        String tenantDbName = TenantContext.getCurrentTenant();
        String accessToken = jwtProvider.generateAccessToken(user.getId(), user.getUsername(), tenantDbName);

        return new TokenRefreshResponse(
                accessToken,
                newRefresh.rawToken(),
                newRefresh.expiresAt()
        );
    }

    @Transactional
    public void logout(UUID userId) {
        refreshTokenService.revokeAllForUser(userId);
    }
}
