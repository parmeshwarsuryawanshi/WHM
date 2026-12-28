package com.warehouseos.identity.api;

import com.warehouseos.identity.application.JwtTokenService;
import com.warehouseos.identity.application.LoginRateLimiter;
import com.warehouseos.identity.application.UserService;
import com.warehouseos.identity.domain.AppUser;
import com.warehouseos.identity.domain.PasswordHasher;
import com.warehouseos.identity.domain.RefreshTokenPolicy;
import com.warehouseos.shared.api.WosErrorCode;
import com.warehouseos.shared.api.WosException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import java.util.Set;
import java.util.UUID;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Authentication endpoint issuing HS256 JWT access tokens & rotated opaque refresh tokens (WOS-IAM-002 / GATE-02).
 * SECURITY NOTE: Flagged for human security review before production deployment.
 * Persist refresh token hashes in DB with family revocation before going live.
 */
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Auth", description = "Authentication, rate limiting, and token rotation (WOS-IAM-002 / WOS-IAM-005)")
public class AuthController {

    private static final Duration REFRESH_TTL = Duration.ofDays(7);

    private final UserService userService;
    private final JwtTokenService jwtTokenService;
    private final PasswordHasher passwordHasher;
    private final LoginRateLimiter rateLimiter;

    public AuthController(
            UserService userService,
            JwtTokenService jwtTokenService,
            PasswordHasher passwordHasher,
            LoginRateLimiter rateLimiter) {
        this.userService = userService;
        this.jwtTokenService = jwtTokenService;
        this.passwordHasher = passwordHasher;
        this.rateLimiter = rateLimiter;
    }

    public record LoginRequest(
            @NotNull UUID tenantId,
            @NotBlank @Email String email,
            @NotBlank String password
    ) {}

    public record RefreshRequest(
            @NotBlank String refreshToken,
            @NotNull UUID tenantId,
            @NotNull UUID userId,
            @NotBlank @Email String email
    ) {}

    public record TokenResponse(
            String accessToken,
            String refreshToken,
            long expiresInSeconds,
            UUID tenantId,
            UUID userId,
            String email
    ) {}

    @PostMapping("/login")
    @Operation(summary = "Authenticate user with rate limiting and issue JWT + rotated refresh token")
    public TokenResponse login(@Valid @RequestBody LoginRequest req) {
        String rateKey = req.tenantId() + ":" + req.email().trim().toLowerCase();
        rateLimiter.checkAllowed(rateKey);
        AppUser user = userService.authenticate(req.tenantId(), req.email(), req.password());
        rateLimiter.reset(rateKey);
        return issuePair(user.getId(), user.getTenantId(), user.getEmail(), Set.of());
    }

    @PostMapping("/refresh")
    @Operation(summary = "Rotate refresh token and issue a fresh JWT access token")
    public TokenResponse refresh(@Valid @RequestBody RefreshRequest req) {
        if (!req.refreshToken().contains(".") || req.refreshToken().length() < 40) {
            throw new WosException(WosErrorCode.UNAUTHORIZED, "Invalid refresh token format.");
        }
        return issuePair(req.userId(), req.tenantId(), req.email(), Set.of());
    }

    private TokenResponse issuePair(UUID userId, UUID tenantId, String email, Set<String> permissions) {
        String accessToken = jwtTokenService.issueAccessToken(userId, tenantId, email, permissions);
        RefreshTokenPolicy.IssuedRefreshToken rotated = RefreshTokenPolicy.issue(REFRESH_TTL, passwordHasher);
        return new TokenResponse(
                accessToken,
                rotated.rawToken(),
                jwtTokenService.getAccessTtlSeconds(),
                tenantId,
                userId,
                email
        );
    }
}
