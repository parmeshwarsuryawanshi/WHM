package com.warehouseos.identity.api;

import com.warehouseos.identity.application.UserService;
import com.warehouseos.identity.domain.AppUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "IAM", description = "User invitation, registration, and directory (WOS-IAM-001)")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    public record RegisterUserRequest(
            @NotBlank @Email @Size(max = 255) String email,
            @NotBlank @Size(min = 10, max = 128) String password,
            @NotBlank @Size(max = 160) String fullName
    ) {}

    // Never expose passwordHash in API responses
    public record UserResponse(UUID id, UUID tenantId, String email, String fullName, String status, boolean mfaEnabled) {
        static UserResponse from(AppUser u) {
            return new UserResponse(u.getId(), u.getTenantId(), u.getEmail(), u.getFullName(), u.getStatus().name(), u.isMfaEnabled());
        }
    }

    @PostMapping
    @Operation(summary = "Invite or register a user inside the verified tenant")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterUserRequest req) {
        AppUser created = userService.registerUser(req.email(), req.password(), req.fullName(), AppUser.Status.ACTIVE);
        return ResponseEntity.status(HttpStatus.CREATED).body(UserResponse.from(created));
    }

    @GetMapping
    @Operation(summary = "List users inside the verified tenant")
    public List<UserResponse> list() {
        return userService.listUsers().stream().map(UserResponse::from).toList();
    }
}
