package com.warehouseos.identity.api;

import com.warehouseos.identity.application.UserService;
import com.warehouseos.identity.domain.AppUser;
import com.warehouseos.identity.application.JwtTokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Set;
import java.util.UUID;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Authentication endpoint issuing HS256 JWT access tokens (WOS-IAM-002).
 * SECURITY NOTE: Flagged for human security review before production deployment.
 */
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Auth", description = "Authentication and token issuance (WOS-IAM-002)")
public class AuthController {

    private final UserService userService;
    private final JwtTokenService jwtTokenService;

    public AuthController(UserService userService, JwtTokenService jwtTokenService) {
        this.userService = userService;
        this.jwtTokenService = jwtTokenService;
    }

    public record LoginRequest(
            @NotNull UUID tenantId,
            @NotBlank @Email String email,
            @NotBlank String password
    ) {}

    public record TokenResponse(
            String accessToken,
            long expiresInSeconds,
            UUID tenantId,
            UUID userId,
            String email
    ) {}

    @PostMapping("/login")
    @Operation(summary = "Authenticate user and issue JWT access token")
    public TokenResponse login(@Valid @RequestBody LoginRequest req) {
        AppUser user = userService.authenticate(req.tenantId(), req.email(), req.password());
        String token = jwtTokenService.issueAccessToken(
                user.getId(), user.getTenantId(), user.getEmail(), Set.of());
        return new TokenResponse(
                token,
                jwtTokenService.getAccessTtlSeconds(),
                user.getTenantId(),
                user.getId(),
                user.getEmail()
        );
    }
}
